/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2025 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.sodg;

import com.jcabi.xml.XML;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import org.eolang.jucs.ClasspathSource;
import org.eolang.parser.EoSyntax;
import org.eolang.xax.XtSticky;
import org.eolang.xax.XtYaml;
import org.eolang.xax.Xtory;
import org.hamcrest.MatcherAssert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;

/**
 * Test cases for {@link Sodg}.
 *
 * @since 0.1
 */
final class SodgTest {

    @Test
    void convertsToGraph() throws IOException {
        final StringBuilder program = new StringBuilder(1000);
        for (int idx = 0; idx < 40; ++idx) {
            for (int spc = 0; spc < idx; ++spc) {
                program.append("  ");
            }
            program.append(String.format("[x y z] > foo%n"));
        }
        MatcherAssert.assertThat(
            "Expected locator to exist in the generated graph",
            ".foo .foo",
            new ExistsIn(new Sodg(new EoSyntax(program.toString()).parsed()).value())
        );
    }

    @ParameterizedTest
    @ClasspathSource(value = "org/eolang/maven/sodg/sodgs/", glob = "**.yaml")
    @SuppressWarnings("unchecked")
    void generatesSodgForPacks(final String pack) throws IOException {
        final Xtory xtory = new XtSticky(new XtYaml(pack));
        Assumptions.assumeTrue(xtory.map().get("skip") == null, "This pack is skipped");
        final XML graph = new Sodg(
            new EoSyntax(xtory.map().get("input").toString()).parsed()
        ).value();
        final Collection<Executable> assertions = new ArrayList<>(0);
        for (final String loc : (Iterable<String>) xtory.map().get("locators")) {
            assertions.add(
                () -> MatcherAssert.assertThat(
                    "Expected locator to be present in the generated graph",
                    loc,
                    new ExistsIn(graph)
                )
            );
        }
        Assertions.assertAll(assertions);
    }
}
