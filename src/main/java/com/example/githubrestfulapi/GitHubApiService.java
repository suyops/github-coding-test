package com.example.githubrestfulapi;

import com.alibaba.fastjson2.JSONObject;
import com.example.githubrestfulapi.model.Result;
import com.example.githubrestfulapi.model.TokenProperties;
import com.example.githubrestfulapi.util.CryptoUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.security.GeneralSecurityException;
import java.time.format.DateTimeFormatter;

@Service
public class GitHubApiService {
    @Autowired
    private TokenProperties tokenProperties;
    private static final String url = "https://api.github.com/repos/{owner}/{repositoryName}";

    /**
     * Obtain the specified repository information of the designated user
     *
     * @param owner          gitHub username
     * @param repositoryName repository
     * @return Result repository info
     */
    public Result getRepositoriesInfo(String owner, String repositoryName) {
        //build token and url
        String resultStr = getRequest(url, owner, repositoryName);
        //parse json
        JSONObject jsonObject = JSONObject.parseObject(resultStr);
        //build result
        return buildResult(jsonObject);
    }

    private Result buildResult(JSONObject jsonObject) {
        Result result = new Result();
        result.setFullName(jsonObject.getString("full_name"));
        result.setCloneUrl(jsonObject.getString("clone_url"));
        result.setCreatedAt(jsonObject.getLocalDateTime("created_at").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        result.setDescription(jsonObject.getString("description"));
        result.setStars(jsonObject.getInteger("stargazers_count"));
        return result;
    }

    private String getRequest(String queryUrl, String... params) {
        //set request header
        HttpHeaders httpHeaders = new HttpHeaders();
        String decrypt;
        try {
            decrypt = CryptoUtil.decrypt(tokenProperties.getToken());
        } catch (GeneralSecurityException ex) {
            throw new RuntimeException("token解密失败:" + ex.getMessage());
        }
        String token = "token" + " " + decrypt;
        httpHeaders.set("Authorization", token);
        HttpEntity<String> requestEntity = new HttpEntity<>(httpHeaders);

        //build request
        RestTemplate restTemplate = new RestTemplate();
        try {
            ResponseEntity<String> response = restTemplate
                    .exchange(queryUrl, HttpMethod.GET, requestEntity, String.class, params);
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                throw new RuntimeException("获取仓库信息失败，状态码:" + response.getStatusCode());
            }
        } catch (HttpClientErrorException ex) {
            // Handle exceptions :404、403
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new RuntimeException("用户名或仓库不存在");
            } else if (ex.getStatusCode() == HttpStatus.FORBIDDEN) {
                throw new RuntimeException("API请求受限，请稍后再试");
            } else {
                throw new RuntimeException("请求GitHub 失败:" + ex.getMessage());
            }
        } catch (Exception e) {
            throw new RuntimeException("发生未知错误:" + e.getMessage());
        }
    }
}
