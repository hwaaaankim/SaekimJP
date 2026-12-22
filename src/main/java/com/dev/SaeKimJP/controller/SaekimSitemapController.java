package com.dev.SaeKimJP.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import jakarta.persistence.EntityManager;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SaekimSitemapController {
    private final EntityManager entityManager;
    private final String template;

    public SaekimSitemapController(EntityManager entityManager) throws IOException {
        this.entityManager = entityManager;
        try (var input = new ClassPathResource("seo/sitemap.xml").getInputStream()) {
            template = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Transactional(readOnly = true)
    @GetMapping(value = "/sitemap.xml", produces = "application/xml;charset=UTF-8")
    public byte[] sitemap() {
        // 현재 공개 이벤트 목록과 상세는 종료 여부와 관계없이 모든 등록 건을 제공합니다.
        List<Long> ids = entityManager.createQuery(
                "select e.id from Event e order by e.id desc", Long.class)
                .setMaxResults(49989).getResultList();
        StringBuilder events = new StringBuilder();
        for (Long id : ids) {
            events.append("  <url><loc>https://saekimpsjp.com/eventDetailPage/")
                  .append(id).append("</loc></url>\n");
        }
        return template.replace("</urlset>", events + "</urlset>").getBytes(StandardCharsets.UTF_8);
    }
}
