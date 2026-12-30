import { defineConfig } from '@apps-in-toss/web-framework/config';

export default defineConfig({
  appName: 'bandalart',
  permissions: [],
  navigationBar: { withBackButton: true, withHomeButton: true, theme: 'light' },
  webBundleDir: 'dist/web',
});
