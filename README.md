<!---
 Licensed to the Apache Software Foundation (ASF) under one or more
 contributor license agreements.  See the NOTICE file distributed with
 this work for additional information regarding copyright ownership.
 The ASF licenses this file to You under the Apache License, Version 2.0
 (the "License"); you may not use this file except in compliance with
 the License.  You may obtain a copy of the License at

      http://www.apache.org/licenses/LICENSE-2.0

 Unless required by applicable law or agreed to in writing, software
 distributed under the License is distributed on an "AS IS" BASIS,
 WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 See the License for the specific language governing permissions and
 limitations under the License.
-->

# Apache Maven Changelog Plugin

[![Apache License, Version 2.0, January 2004](https://img.shields.io/github/license/apache/maven.svg?label=License)](https://www.apache.org/licenses/LICENSE-2.0)
[![Maven Central](https://img.shields.io/maven-central/v/org.apache.maven.plugins/maven-changelog-plugin.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/org.apache.maven.plugins/maven-changelog-plugin)
[![Reproducible Builds](https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/jvm-repo-rebuild/reproducible-central/master/content/org/apache/maven/plugins/maven-changelog-plugin/badge.json)](https://github.com/jvm-repo-rebuild/reproducible-central/blob/master/content/org/apache/maven/plugins/maven-changelog-plugin/README.md)
[![Verify](https://github.com/apache/maven-changelog-plugin/actions/workflows/maven-verify.yml/badge.svg)](https://github.com/apache/maven-changelog-plugin/actions/workflows/maven-verify.yml)

A report plugin that reads the history of your SCM and adds three pages to the
project site: the changes in a date, range or tag interval (`changelog`), the
commits per developer (`dev-activity`), and the most changed files
(`file-activity`).

It requires Maven 3.9.0 or later, Java 8 or later, and maven-site-plugin
3.20.0 or later (Doxia 2). It bundles the Git,
Mercurial, Subversion and local providers of Maven SCM 2; another provider can be
added as a plugin dependency.

```shell
mvn site                                        # the reports, as configured in <reporting>
mvn changelog:changelog -Dchangelog.range=30    # one report, standalone
```

- Documentation: <https://maven.apache.org/plugins/maven-changelog-plugin/>
- Goals: <https://maven.apache.org/plugins/maven-changelog-plugin/plugin-info.html>
- Troubleshooting: <https://maven.apache.org/plugins/maven-changelog-plugin/usage.html#Troubleshooting>
- Issues: <https://github.com/apache/maven-changelog-plugin/issues>
- Security reports: see [SECURITY.md](SECURITY.md); never a public issue
- Contributing: see [CONTRIBUTING.md](CONTRIBUTING.md) and [AGENTS.md](AGENTS.md)

## Build

```shell
mvn verify                  # unit tests
mvn -P run-its verify       # unit tests and integration tests
```
