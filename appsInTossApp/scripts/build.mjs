import { build } from 'esbuild';
import { spawnSync } from 'node:child_process';
import { cp, readFile, rm, writeFile } from 'node:fs/promises';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const app = join(dirname(fileURLToPath(import.meta.url)), '..');
const out = join(app, 'dist/web');

const gradle = spawnSync(
  './gradlew',
  [':appsInTossApp:composeCompatibilityBrowserDistribution', ':appsInTossApp:prepareAppsInTossBridge'],
  { cwd: join(app, '..'), stdio: 'inherit' },
);
if (gradle.status !== 0) process.exit(gradle.status ?? 1);

await rm(out, { recursive: true, force: true });
await cp(join(app, 'build/dist/composeWebCompatibility/productionExecutable'), out, { recursive: true });
await build({
  entryPoints: [join(app, 'build/ait-cmp-sdk/ait-cmp-bridge/index.mjs')],
  outfile: join(out, 'ait-bridge.js'),
  bundle: true,
  format: 'iife',
  platform: 'browser',
  minify: true,
  nodePaths: [join(app, 'node_modules')],
  define: { 'process.env.NODE_ENV': '"production"' },
});

// 브리지는 Compose 앱보다 먼저 실행돼야 한다.
const index = join(out, 'index.html');
const html = await readFile(index, 'utf8');
await writeFile(index, html.replace('<head>', '<head>\n    <script src="./ait-bridge.js"></script>'));
