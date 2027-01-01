import { createReadStream } from 'node:fs';
import { stat } from 'node:fs/promises';
import { createServer } from 'node:http';
import path from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const appDirectory = path.dirname(fileURLToPath(import.meta.url));
const defaultStaticDirectory = path.join(appDirectory, 'dist');

const contentTypes = new Map([
  ['.css', 'text/css; charset=utf-8'],
  ['.eot', 'application/vnd.ms-fontobject'],
  ['.html', 'text/html; charset=utf-8'],
  ['.ico', 'image/x-icon'],
  ['.jpeg', 'image/jpeg'],
  ['.jpg', 'image/jpeg'],
  ['.js', 'text/javascript; charset=utf-8'],
  ['.json', 'application/json; charset=utf-8'],
  ['.png', 'image/png'],
  ['.svg', 'image/svg+xml'],
  ['.ttf', 'font/ttf'],
  ['.txt', 'text/plain; charset=utf-8'],
  ['.wasm', 'application/wasm'],
  ['.webp', 'image/webp'],
  ['.woff', 'font/woff'],
  ['.woff2', 'font/woff2'],
]);

function sendText(response, statusCode, message) {
  response.writeHead(statusCode, {
    'Content-Type': 'text/plain; charset=utf-8',
    'X-Content-Type-Options': 'nosniff',
  });
  response.end(message);
}

async function findFile(staticDirectory, pathname) {
  const filePath = path.resolve(staticDirectory, `.${pathname}`);
  const relativePath = path.relative(staticDirectory, filePath);
  if (
    relativePath === '..' ||
    relativePath.startsWith(`..${path.sep}`) ||
    path.isAbsolute(relativePath)
  ) {
    return { unsafe: true };
  }

  try {
    const fileStat = await stat(filePath);
    return fileStat.isFile() ? { filePath } : null;
  } catch (error) {
    if (error.code === 'ENOENT' || error.code === 'ENOTDIR') {
      return null;
    }
    throw error;
  }
}

function serveFile(request, response, filePath, staticDirectory) {
  const extension = path.extname(filePath).toLowerCase();
  const isIndex = filePath === path.join(staticDirectory, 'index.html');
  const isBuiltAsset = filePath.startsWith(path.join(staticDirectory, 'assets') + path.sep);

  response.writeHead(200, {
    'Cache-Control': isIndex
      ? 'no-cache'
      : isBuiltAsset
        ? 'public, max-age=31536000, immutable'
        : 'public, max-age=3600',
    'Content-Type': contentTypes.get(extension) || 'application/octet-stream',
    'Referrer-Policy': 'strict-origin-when-cross-origin',
    'X-Content-Type-Options': 'nosniff',
    'X-Frame-Options': 'DENY',
  });

  if (request.method === 'HEAD') {
    response.end();
    return;
  }

  const stream = createReadStream(filePath);
  stream.on('error', (error) => {
    console.error('Unable to stream frontend file:', error);
    if (!response.headersSent) {
      sendText(response, 500, 'Internal server error');
    } else {
      response.destroy(error);
    }
  });
  stream.pipe(response);
}

export function createFrontendServer({
  staticDirectory = defaultStaticDirectory,
} = {}) {
  const resolvedStaticDirectory = path.resolve(staticDirectory);
  const indexPath = path.join(resolvedStaticDirectory, 'index.html');

  return createServer((request, response) => {
    void (async () => {
      if (request.method !== 'GET' && request.method !== 'HEAD') {
        response.writeHead(405, { Allow: 'GET, HEAD' });
        response.end();
        return;
      }

      let pathname;
      try {
        pathname = decodeURIComponent(
          new URL(request.url || '/', 'http://localhost').pathname,
        );
      } catch {
        sendText(response, 400, 'Bad request');
        return;
      }

      if (pathname === '/healthz') {
        response.writeHead(200, {
          'Content-Type': 'application/json; charset=utf-8',
          'Cache-Control': 'no-store',
        });
        response.end(request.method === 'HEAD' ? undefined : '{"status":"UP"}');
        return;
      }

      if (pathname === '/api' || pathname.startsWith('/api/')) {
        sendText(response, 404, 'Not found');
        return;
      }

      const requestedFile = await findFile(resolvedStaticDirectory, pathname);
      if (requestedFile?.unsafe) {
        sendText(response, 400, 'Bad request');
        return;
      }

      if (requestedFile) {
        serveFile(request, response, requestedFile.filePath, resolvedStaticDirectory);
        return;
      }

      if (pathname === '/' || request.headers.accept?.includes('text/html')) {
        serveFile(request, response, indexPath, resolvedStaticDirectory);
        return;
      }

      sendText(response, 404, 'Not found');
    })().catch((error) => {
      console.error('Frontend request failed:', error);
      if (!response.headersSent) {
        sendText(response, 500, 'Internal server error');
      } else {
        response.destroy(error);
      }
    });
  });
}

const invokedPath = process.argv[1]
  ? pathToFileURL(path.resolve(process.argv[1])).href
  : undefined;

if (invokedPath === import.meta.url) {
  const port = Number(process.env.PORT || 3000);
  if (!Number.isInteger(port) || port < 1 || port > 65535) {
    throw new Error('PORT must be an integer between 1 and 65535.');
  }

  const server = createFrontendServer({
    staticDirectory: process.env.STATIC_DIRECTORY || defaultStaticDirectory,
  });

  server.listen(port, '0.0.0.0', () => {
    console.log(`Frontend server listening on port ${port}`);
  });

  for (const signal of ['SIGINT', 'SIGTERM']) {
    process.on(signal, () => {
      server.close((error) => {
        if (error) {
          console.error('Failed to close frontend server:', error);
          process.exitCode = 1;
        }
      });
    });
  }
}
