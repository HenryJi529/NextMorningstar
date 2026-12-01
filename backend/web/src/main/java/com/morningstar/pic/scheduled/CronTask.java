package com.morningstar.pic.scheduled;

import com.morningstar.infra.exception.BaseException;
import com.morningstar.infra.response.ResponseCode;
import com.morningstar.pic.dao.mapper.ConfigMapper;
import com.morningstar.pic.pojo.po.Config;
import com.morningstar.pic.service.ConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("picCronTask")
@RequiredArgsConstructor
@Slf4j
public class CronTask {
    private final ConfigService configService;

    private final ConfigMapper configMapper;

    @Scheduled(fixedDelay = 1000 * 60 * 60 * 24)
    public void clearUselessPats() {
        List<Config> configs = configMapper.selectList(null);
        for (Config config : configs) {
            try {
                configService.validateGithubPat(config.getGithubPat());
                configService.createOrUpdateRepoReadme(config.getUserId());
            } catch (BaseException e) {
                if (ResponseCode.PIC_GITHUB_PAT_INVALID.name().equals(e.getCode())
                        || ResponseCode.PIC_GITHUB_REPO_ACCESS_DENIED.name().equals(e.getCode())) {
                    log.warn("图床配置不可用，删除配置: userId={}, reason={}",
                            config.getUserId(), e.getMessage());
                    configMapper.deleteById(config.getUserId());
                } else {
                    log.error("校验图床配置失败，保留配置: userId={}",
                            config.getUserId(), e);
                }
            } catch (RuntimeException e) {
                log.error("清理图床配置时出现异常，本次跳过清理: userId={}",
                        config.getUserId(), e);
            }
        }
    }
}
