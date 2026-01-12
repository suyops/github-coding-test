package com.example.githubrestfulapi;


import com.example.githubrestfulapi.model.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/")
public class GitHubApiRequestController {
    @Autowired
    private GitHubApiService gitHubApiService;


    @GetMapping("/repositories/{owner}/{repositoryName}")
    public ResponseEntity<?> getRepositoriesInfo(@PathVariable("owner") String owner, @PathVariable("repositoryName") String repositoryName) {
        try {
            Result repositoriesInfo = gitHubApiService.getRepositoriesInfo(owner, repositoryName);
            return new ResponseEntity<>(repositoriesInfo, HttpStatus.OK);
        } catch (RuntimeException exception) {
            return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }


}
