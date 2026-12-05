---
title: Upgrading to 3.0.0
---

<!--
Licensed to the Apache Software Foundation (ASF) under one
or more contributor license agreements.  See the NOTICE file
distributed with this work for additional information
regarding copyright ownership.  The ASF licenses this file
to you under the Apache License, Version 2.0 (the
"License"); you may not use this file except in compliance
with the License.  You may obtain a copy of the License at

http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing,
software distributed under the License is distributed on an
"AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
KIND, either express or implied.  See the License for the
specific language governing permissions and limitations
under the License.
-->

# Upgrading to 3.0.0

Version 3.0.0 is the first final release since 2.3. Check these points when you upgrade.

## Requirements

- Maven 3.9.0 or later, and Java 8 or later.
- The reports render with maven-site-plugin 3.12.1 and later 3.x versions. This release builds the
  reports with Doxia 2, and the Doxia 1 site plugins still render them.

## SCM providers

The plugin now uses Maven SCM 2 and bundles the providers for Git (`gitexe`), Mercurial (`hg`),
Subversion (`svnexe`) and the local file system.

The providers for Bazaar, ClearCase, CVS, Jazz, Perforce, StarTeam, Synergy and Visual SourceSafe are
gone: Maven SCM 2 does not have them, so a project on one of those systems cannot use 3.0.0. Other
implementations of a supported system can still be added; see
[Changing Scm Implementation](./changing-scm-impl.html).

## Parameters

- `commentFormat` is removed. It had no effect.
- `omitFileAndRevision` is new: it lists only the date, author and message of each change.
- The `tag` type now works with Subversion; see [Using Tag Type](./examples/configuration-tag-type.html).
- The default `issueLinkUrl` points to the ASF JIRA. Set it if your issues live elsewhere; see
  [Linking Issue IDs](./examples/linking-issues.html).
