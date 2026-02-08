package edu.tum.ase.compiler.service;

import javax.tools.SimpleJavaFileObject;
import java.io.IOException;
import java.net.URI;

/**
 * Implementation of a {@link javax.tools.JavaFileObject} that does not need a file to be
 * created in order to be processed by a {@link javax.tools.JavaCompiler}. Achieves this by wrapping
 * the source code using the "string:///" url mime.
 */
class StringFileObject extends SimpleJavaFileObject {
    private static final String URI_FORMAT = "string:///%s";

    private final String code;

    protected StringFileObject(final String fileName, final String code) {
        super(URI.create(String.format(URI_FORMAT, fileName)), Kind.SOURCE);

        this.code = code;
    }

    @Override
    public CharSequence getCharContent(boolean ignoreEncodingErrors) throws IOException {
        return this.code;
    }
}
