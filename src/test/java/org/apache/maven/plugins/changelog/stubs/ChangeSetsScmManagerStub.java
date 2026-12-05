/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.maven.plugins.changelog.stubs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;

import org.apache.maven.scm.ChangeSet;
import org.apache.maven.scm.command.changelog.ChangeLogScmResult;
import org.apache.maven.scm.command.changelog.ChangeLogSet;
import org.apache.maven.scm.provider.ScmProvider;
import org.apache.maven.scm.repository.ScmRepository;

/**
 * An SCM manager whose provider returns the given change sets.
 */
public class ChangeSetsScmManagerStub extends ScmManagerStub {
    private final ChangeLogSet changeLogSet;

    public ChangeSetsScmManagerStub(ChangeSet... changeSets) {
        // mutable, as the providers return it: the report filters it in place
        changeLogSet = new ChangeLogSet(new ArrayList<>(Arrays.asList(changeSets)), new Date(0), new Date());
    }

    @Override
    public ScmProvider getProviderByRepository(ScmRepository scmRepository) {
        return new ScmProviderStub() {
            @Override
            protected ChangeLogScmResult getChangeLogScmResult() {
                return new ChangeLogScmResult("", changeLogSet);
            }
        };
    }
}
