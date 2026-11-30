/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2025 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.sodg;

import com.jcabi.xml.XML;
import com.jcabi.xml.XMLDocument;
import com.yegor256.xsline.Shift;
import com.yegor256.xsline.Train;
import com.yegor256.xsline.Xsline;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import org.cactoos.list.ListOf;
import org.xembly.Directive;
import org.xembly.Directives;
import org.w3c.dom.Node;
import org.xembly.ImpossibleModificationException;
import org.xembly.Xembler;

/**
 * SODG.
 *
 * @since 0.1
 */
final class Sodg {

    /**
     * Before transformation.
     */
    private final XML before;

    /**
     * Transformation train.
     */
    private final Train<Shift> train;

    /**
     * Ctor.
     *
     * @param xmir Xmir XML
     */
    Sodg(final XML xmir) {
        this(xmir, Level.INFO);
    }

    /**
     * Ctor.
     *
     * @param before Xmir before transformation
     * @param level Logging level
     */
    private Sodg(final XML before, final Level level) {
        this(before, new TrSodg(level));
    }

    /**
     * Ctor.
     *
     * @param before Before transformation
     * @param train Transformation steps
     */
    private Sodg(final XML before, final Train<Shift> train) {
        this.before = before;
        this.train = train;
    }

    /**
     * Transform to the graph in XML.
     *
     * <p>XMIR is translated to SODG instructions, then to Xembly directives,
     * and the directives are applied to build the final graph.</p>
     *
     * @return Graph XML
     */
    XML value() {
        final XML sodg = this.withTime(new Xsline(this.train).pass(this.before));
        final String xembly = new Xsline(new TrXembly()).pass(sodg)
            .xpath("/xembly/text()").get(0);
        final List<Directive> directives = new ListOf<>(new Directives(xembly));
        return new Xsline(new TrFinish(Level.INFO)).pass(
            new XMLDocument(
                new Xembler(
                    new Directives()
                        .append(Collections.singleton(directives.remove(0)))
                        .append(directives)
                ).domQuietly()
            )
        );
    }

    /**
     * Add the creation time to SODG as a meta instruction.
     *
     * @param sodg SODG XML
     * @return SODG XML with the time
     */
    private XML withTime(final XML sodg) {
        final Node node = sodg.deepCopy();
        try {
            new Xembler(
                new Directives()
                    .xpath("/sodg")
                    .add("i").attr("name", "meta")
                    .add("a").set("$meta-time").up()
                    .add("a").set(new HexedUtf(Instant.now().toString()).asString()).up()
                    .add("c")
            ).apply(node);
        } catch (final ImpossibleModificationException ex) {
            throw new IllegalStateException("Failed to add the time to SODG", ex);
        }
        return new XMLDocument(node);
    }
}
