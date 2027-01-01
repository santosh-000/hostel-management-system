import assert from 'node:assert/strict';
import { mkdtemp, rm, writeFile } from 'node:fs/promises';
import { after, before, test } from 'node:test';
import os from 'node:os';
import path from 'node:path';
import { createFrontendServer } from './server.mjs';

let server;
let staticDirectory;
let baseUrl;

before(async () => {
  staticDirectory = await mkdtemp(path.join(os.tmpdir(), 'hostel-frontend-'));
  await writeFile(
    path.join(staticDirectory, 'index.html'),
    '<!doctype html><div id="root"></div>',
  );
  server = createFrontendServer({ staticDirectory });
  await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));
  baseUrl = `http://127.0.0.1:${server.address().port}`;
});

after(async () => {
  await new Promise((resolve, reject) => {
    server.close((error) => (error ? reject(error) : resolve()));
  });
  await rm(staticDirectory, { recursive: true, force: true });
});

test('serves the SPA entry point for frontend routes', async () => {
  const rootResponse = await fetch(`${baseUrl}/`);
  assert.equal(rootResponse.status, 200);
  assert.match(await rootResponse.text(), /id="root"/);

  const response = await fetch(`${baseUrl}/subscription-plans`, {
    headers: { Accept: 'text/html' },
  });

  assert.equal(response.status, 200);
  assert.match(await response.text(), /id="root"/);
  assert.match(response.headers.get('cache-control'), /no-cache/);
});

test('does not rewrite API paths to the SPA', async () => {
  const response = await fetch(`${baseUrl}/api/health`, {
    headers: { Accept: 'text/html' },
  });

  assert.equal(response.status, 404);
});

test('exposes a Kubernetes health endpoint', async () => {
  const response = await fetch(`${baseUrl}/healthz`);

  assert.equal(response.status, 200);
  assert.deepEqual(await response.json(), { status: 'UP' });
});
