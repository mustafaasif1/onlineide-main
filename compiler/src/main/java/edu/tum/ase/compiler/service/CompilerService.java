package edu.tum.ase.compiler.service;

import edu.tum.ase.compiler.model.SourceCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.tools.JavaCompiler;
import javax.tools.JavaCompiler.CompilationTask;
import javax.tools.ToolProvider;
import java.io.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service that handles the compilation of java files by wrapping them into custom {@link StringFileObject}s
 * for the system {@link JavaCompiler} to pick up.
 */
@Service
public class CompilerService {
    private static final Logger LOG = LoggerFactory.getLogger(CompilerService.class);
    private static final JavaCompiler COMPILER = ToolProvider.getSystemJavaCompiler();

    public SourceCode compile(final SourceCode sourceCode) throws IOException, InterruptedException {
        if(sourceCode.getFileName().endsWith(".c")) {
            return compileC(sourceCode);
        } else if(sourceCode.getFileName().endsWith(".java")) {
            return compileJava(sourceCode);
        }

        throw new RuntimeException("Not a valid source file extension!");
    }

    private SourceCode compileC(final SourceCode sourceCode) throws IOException, InterruptedException {
        final Path temp = Files.createTempFile("", sourceCode.getFileName());
        Files.writeString(temp, sourceCode.getCode());
        final Process process = gccProcess(temp.toAbsolutePath().toString().replace("\\", "/"));

        // Wait for the process to finish
        int exitCode = process.waitFor();

        final SourceCode compiledCode = new SourceCode(sourceCode.getCode(), sourceCode.getFileName());
        if (exitCode == 0) {
            compiledCode.setCompilable(true);
        } else {
            // Compilation failed
            final BufferedReader stdout = new BufferedReader(new InputStreamReader(process.getInputStream()));
            final BufferedReader stderr = new BufferedReader(new InputStreamReader(process.getErrorStream()));

            compiledCode.setStdout(stdout.lines().collect(Collectors.joining("\n")));
            compiledCode.setStderr(stderr.lines().collect(Collectors.joining("\n")));
        }

        return compiledCode;
    }

    /**
     * Compiles the given source code using javac.
     *
     * @param sourceCode Source code to compile
     * @return The compiled source code, errors are written to {@link SourceCode#getStderr()}.
     */
    private SourceCode compileJava(final SourceCode sourceCode) {
        try (
                // Currently we dont use stdout.. But hey its there :D
                final ByteArrayOutputStream stdout = new ByteArrayOutputStream();
                final ByteArrayOutputStream stderr = new ByteArrayOutputStream()
        ) {
            final CompilationTask task = COMPILER.getTask(
                    new OutputStreamWriter(stderr), // Write output to stderr
                    null, // Default file manager
                    null, // No need for any special diagnostics
                    null, // No additional options needed
                    null, // Only compile the files with no regards to classes
                    List.of(new StringFileObject(sourceCode.getFileName(), sourceCode.getCode()))
            );

            final SourceCode compiledCode = new SourceCode(sourceCode.getCode(), sourceCode.getFileName());
            LOG.info("Compiling source file {}...", sourceCode.getFileName());
            compiledCode.setCompilable(task.call());
            compiledCode.setStdout(stdout.toString());
            compiledCode.setStderr(stderr.toString());

            LOG.info("Compiled source file {}!", sourceCode.getFileName());
            return compiledCode;
        } catch (final IOException e) {
            LOG.error("Failed to open output streams!", e);
            return sourceCode;
        }

    }

    private static Process gccProcess(final String filePath) throws IOException {
        System.out.println(filePath);
        // Adjust compilation command based on the operating system
        final String[] command = new String[]{"gcc", filePath};

        // Execute the compilation command
        final ProcessBuilder processBuilder = new ProcessBuilder(command);
        return processBuilder.start();
    }
}
