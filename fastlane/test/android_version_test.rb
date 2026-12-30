# frozen_string_literal: true

require "fileutils"
require "tmpdir"

# Gradle(AndroidApplicationPlugin)과 Fastfile이 같은 versionCode를 계산하는지 확인한다.
fastfile = File.read(File.expand_path("../Fastfile", __dir__))

[
  { minor: 10, patch: 3, offset: 1, expected: ["2.10.3", 21_004] },
  { minor: 11, patch: 0, offset: 0, expected: ["2.11.0", 21_100] },
].each do |test_case|
  Dir.mktmpdir do |root|
    FileUtils.mkdir_p(File.join(root, "gradle"))
    File.write(File.join(root, "gradle/libs.versions.toml"), <<~TOML)
      majorVersion = "2"
      minorVersion = "#{test_case[:minor]}"
      patchVersion = "#{test_case[:patch]}"
      androidVersionCodeOffset = "#{test_case[:offset]}"
    TOML
    context = Module.new
    context.const_set(:REPO_ROOT, root)
    context.module_eval(fastfile[/^def android_version$.*?^end$/m])
    actual = Object.new.extend(context).send(:android_version)
    raise "Expected #{test_case[:expected]}, got #{actual}" unless actual == test_case[:expected]
  end
end

puts "Android version code test passed"
