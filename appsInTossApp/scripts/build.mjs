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

// 웹 번들에서는 regular/bold 두 가지 Pretendard 폰트만 사용해 번들 크기를 줄인다.
const fontDir = join(out, 'composeResources/bandalart.core.designsystem.generated.resources/font');
await Promise.all([
  rm(join(fontDir, 'pretendard_medium.otf'), { force: true }),
  rm(join(fontDir, 'pretendard_semi_bold.otf'), { force: true }),
]);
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

// 데이터베이스는 워커에서 실행된다. 워커는 같은 폴더의 sqlite3.wasm을 읽는다.
await build({
  entryPoints: [join(app, 'worker/sqlite-worker.js')],
  outfile: join(out, 'sqlite-worker.js'),
  bundle: true,
  format: 'esm',
  platform: 'browser',
  minify: true,
});
await cp(join(app, 'node_modules/@sqlite.org/sqlite-wasm/dist/sqlite3.wasm'), join(out, 'sqlite3.wasm'));

// 브리지는 Compose 앱보다 먼저 실행돼야 한다.
const index = join(out, 'index.html');
const html = await readFile(index, 'utf8');
await writeFile(index, html.replace('<head>', '<head>\n    <script src="./ait-bridge.js"></script>'));
