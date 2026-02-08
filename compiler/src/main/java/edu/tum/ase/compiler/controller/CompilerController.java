package edu.tum.ase.compiler.controller;

import edu.tum.ase.compiler.model.SourceCode;
import edu.tum.ase.compiler.service.CompilerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

/**
 * Controller that handles requests to the compiler endpoint.
 */
@RestController
public class CompilerController {

    @Autowired
    private CompilerService compilerService;

    @RequestMapping(
            path = "/api/compile",
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public SourceCode compile(@RequestBody final SourceCode sourceCode) throws IOException, InterruptedException {
        return this.compilerService.compile(sourceCode);
    }
}
