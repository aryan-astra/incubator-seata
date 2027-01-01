/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.seata.benchmark.executor;

import org.apache.seata.benchmark.config.BenchmarkConfig;
import org.apache.seata.core.model.BranchType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SagaRollbackPercentageTest {

    @ParameterizedTest
    @CsvSource({"1, 0, , true", "3, 0, , true", "1, 100, , false", "3, 100, , false", "3, 100, payment, false"})
    void honorsRollbackExtremes(int branches, int percentage, String step, boolean shouldCommit) {
        BenchmarkConfig config = new BenchmarkConfig();
        config.setMode(BranchType.SAGA);
        config.setThreads(1);
        config.setBranches(branches);
        config.setRollbackPercentage(percentage);
        config.setSagaFailStep(step);
        config.setSagaRandomSeed(42L);
        config.validate();

        SagaModeExecutor executor = new SagaModeExecutor(config);
        try {
            executor.init();
            for (int i = 0; i < 10; i++) {
                assertEquals(shouldCommit, executor.execute().isSuccess());
            }
        } finally {
            executor.destroy();
        }
    }
}
