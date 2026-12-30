project_path = ARGV.fetch(0)
timing = ARGV[1] == "--timing"
project = File.read(project_path)

frameworks = {
  "composeApp" => "ComposeApp.framework",
  "iosWidgetShared" => "IosWidgetShared.framework",
}

frameworks.each do |module_name, framework_name|
  command = "./gradlew :#{module_name}:embedAndSignAppleFrameworkForXcode"
  occurrences = project.scan(command).length
  raise "Expected exactly one #{command} build phase, found #{occurrences}" unless occurrences == 1

  guard =
    [
      'if [ \"YES\" = \"$OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED\" ] && ' \
        '[ -d \"$BUILT_PRODUCTS_DIR/' + framework_name + '\" ]; then',
      'echo \"Reusing cached ' + framework_name + '\"',
      "exit 0",
      "fi",
    ].join('\\n') + '\\n'
  phase =
    if timing
      [
        "kmp_start=$(date +%s)",
        "echo KMP_TIMING module=#{module_name} event=start",
        "if #{command}; then kmp_status=0; else kmp_status=$?; fi",
        "echo KMP_TIMING module=#{module_name} event=end seconds=$(($(date +%s) - kmp_start)) status=$kmp_status",
        "exit $kmp_status",
      ].join('\\n')
    else
      command
    end
  project.sub!(command) { guard + phase }
end

File.write(project_path, project)
