# frozen_string_literal: true

require "fileutils"
require "minitest/autorun"
require "tmpdir"

# Gradle(AndroidApplicationPlugin)과 Fastfile이 같은 versionCode를 계산하는지 확인한다.
class AndroidVersionTest < Minitest::Test
  FASTFILE = File.read(File.expand_path("../Fastfile", __dir__))

  def test_version_code_includes_offset
    assert_equal ["2.10.3", 21_004], android_version(patch: 3, offset: 1)
    assert_equal ["2.11.0", 21_100], android_version(minor: 11, patch: 0, offset: 0)
  end

  private

  def android_version(patch:, offset:, minor: 10)
    Dir.mktmpdir do |root|
      FileUtils.mkdir_p(File.join(root, "gradle"))
      File.write(File.join(root, "gradle/libs.versions.toml"), <<~TOML)
        majorVersion = "2"
        minorVersion = "#{minor}"
        patchVersion = "#{patch}"
        androidVersionCodeOffset = "#{offset}"
      TOML
      context = Module.new
      context.const_set(:REPO_ROOT, root)
      context.module_eval(FASTFILE[/^def android_version$.*?^end$/m])
      Object.new.extend(context).send(:android_version)
    end
  end
end
