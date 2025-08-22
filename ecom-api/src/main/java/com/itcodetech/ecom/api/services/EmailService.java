package com.itcodetech.ecom.api.services;

import com.itcodetech.ecom.api.mail.TemplateRenderer;
import jakarta.annotation.PostConstruct;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.emails.from:Ecom SaaS <no-reply@localhost>}")
    private String from;

    @Value("${app.emails.fromName:Ecom SaaS}")
    private String fromName;

    @Value("${app.portalBaseUrl:http://localhost:5173}")
    private String portalBaseUrl;

    @Value("${app.brand.name:Ecom SaaS}")
    private String brandName;

    @Value("${app.brand.url:http://localhost:5173}")
    private String brandUrl;

    @Value("${app.brand.logoPath:email/brand/logo.png}")
    private String logoPath;

    @Value("${app.brand.socials.instagram:}")
    private String igUrl;

    @Value("${app.brand.socials.facebook:}")
    private String fcUrl;
    @Value("${app.brand.socials.linkedin:}")
    private String liUrl;
    @Value("${app.brand.socials.youtube:}")
    private String ytUrl;
    @Value("${app.brand.socials.whatsapp:}")
    private String waUrl;

    private String templateHtml;
    private final TemplateRenderer templateRenderer;

    private static String safe(String v) {
        return v == null ? "" : HtmlUtils.htmlEscape(v);
    }

    @PostConstruct
    void loadTemplate() {
        try (InputStream is = new ClassPathResource("templates/welcome.html").getInputStream()) {
            templateHtml = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            log.info("[mail] template welcome.html carregado ({} chars)", templateHtml.length());
        } catch (Exception e) {
            log.warn("[mail] template não encontrado; usando fallback. {}", e.getMessage());
            templateHtml = "<html><body><h2>Bem-vindo, {{NAME}}!</h2>"
                    + "<p>Loja <b>{{STORE_NAME}}</b> criada.</p>"
                    + "<p><a href='{{MANAGE_URL}}'>Acessar painel</a></p>"
                    + "<p>© {{YEAR}} {{BRAND_NAME}}</p>"
                    + "</body></html>";
        }
    }

    /** Renderiza um template simples substituindo {{CHAVES}} por valores. */
    private String renderTemplate(String classpathLocation, Map<String, String> vars) {
        try (InputStream is = new ClassPathResource(classpathLocation).getInputStream()) {
            String html = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            for (var e : vars.entrySet()) {
                html = html.replace("{{" + e.getKey() + "}}", e.getValue() == null ? "" : e.getValue());
            }
            return html;
        } catch (Exception e) {
            log.warn("[mail] template {} não encontrado; usando fallback. {}", classpathLocation, e.getMessage());
            // Fallback mínimo quando o arquivo não está disponível
            String code    = vars.getOrDefault("CODE", "");
            String minutes = vars.getOrDefault("MINUTES", "10");
            String name    = vars.getOrDefault("NAME", "");
            return "<html><body><h2>Confirme seu e-mail</h2>"
                    + "<p>Olá, " + name + ".</p>"
                    + "<p>Seu código: <b>" + code + "</b> (expira em " + minutes + " minutos)</p>"
                    + "</body></html>";
        }
    }

    public void sendVerificationCode(String to, String name, String code, int minutes) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper h = new MimeMessageHelper(msg, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());
            preperMimeMessage(h);

            h.setTo(to);
            h.setSubject("Seu código de verificação");

            String verifyUrl = portalBaseUrl
                    + "/verify?email=" + URLEncoder.encode(to, StandardCharsets.UTF_8)
                    + "&code=" + URLEncoder.encode(code, StandardCharsets.UTF_8);

            String logoBlock   = buildLogoBlock(h);
            String socialBlock = buildSocialBlock(h);

            Map<String, String> vars = new LinkedHashMap<>();
            vars.put("NAME",       safe(name));
            vars.put("CODE",       safe(code));              // 6 dígitos
            vars.put("MINUTES",    String.valueOf(minutes)); // expiração
            vars.put("VERIFY_URL", verifyUrl);
            vars.put("LOGO_BLOCK", logoBlock);
            vars.put("SOCIAL_BLOCK", socialBlock);
            vars.put("BRAND_NAME", safe(brandName));
            vars.put("BRAND_URL",  safe(brandUrl));
            vars.put("YEAR",       String.valueOf(Year.now().getValue()));

            String html = renderTemplate("templates/email-verify.html", vars);

            String text = ("Código de verificação: %s%n" +
                    "Esse código expira em %d minutos.%n%n" +
                    "Link direto: %s%n%n— %s")
                    .formatted(code, minutes, verifyUrl, brandName);

            h.setText(text, html);
            mailSender.send(msg);
            log.info("[mail] verificação enviada para {}", to);
        } catch (Exception e) {
            log.warn("[mail] falha ao enviar verificação para {}: {}", to, e.getMessage());
            throw new RuntimeException("Falha ao enviar e-mail de verificação", e);
        }
    }


    public void sendWelcome(String to, String name, String storeName, String subdomain) {
        try {
            String manageUrl = portalBaseUrl + "/login?tenant=" + URLEncoder.encode(subdomain, StandardCharsets.UTF_8);

            Map<String, String> vars = new LinkedHashMap<>();
            vars.put("NAME", HtmlUtils.htmlEscape(name));
            vars.put("EMAIL", HtmlUtils.htmlEscape(to));
            vars.put("STORE_NAME", HtmlUtils.htmlEscape(storeName));
            vars.put("SUBDOMAIN", HtmlUtils.htmlEscape(subdomain));
            vars.put("MANAGE_URL", manageUrl);
            vars.put("YEAR", String.valueOf(Year.now().getValue()));
            vars.put("BRAND_NAME", HtmlUtils.htmlEscape(brandName));
            vars.put("BRAND_URL", HtmlUtils.htmlEscape(brandUrl));

            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper h = new MimeMessageHelper(msg, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());
            preperMimeMessage(h);

            h.setTo(to);
            h.setSubject("Bem-vindo ao " + brandName + " 🚀");

            String logoBlock = buildLogoBlock(h);

            String socialBlock = buildSocialBlock(h);

            String html = templateHtml
                    .replace("{{LOGO_BLOCK}}", logoBlock)
                    .replace("{{SOCIAL_BLOCK}}", socialBlock);
            for (var e : vars.entrySet()) {
                html = html.replace("{{" + e.getKey() + "}}", e.getValue());
            }

            // Corpo texto simples (fallback)
            String text = ("Bem-vindo, %s!\nSua loja %s foi criada.\nAcesse: %s\n\n— %s")
                    .formatted(name, storeName, manageUrl, brandName);

            h.setText(text, html);
            mailSender.send(msg);
            log.info("[mail] enviado OK para {}", to);
        } catch (Exception e) {
            log.warn("[mail] falha ao enviar boas-vindas para {}: {}", to, e.getMessage());
        }
    }

    private String buildLogoBlock(MimeMessageHelper h) {
        try {
            ClassPathResource res = new ClassPathResource(logoPath);
            if (res.exists()) {
                h.addInline("logo", res);
                return "<img src=\"cid:logo\" width=\"160\" height=\"auto\" alt=\"" + HtmlUtils.htmlEscape(brandName)
                        + "\" style=\"display:block\">";
            }
        } catch (Exception ignored) {}
        // fallback em texto, caso não tenha logo
        return "<div style=\"font-family:Arial,Helvetica,sans-serif;font-size:20px;font-weight:700;color:#111\">"
                + HtmlUtils.htmlEscape(brandName) + "</div>";
    }

    protected void preperMimeMessage (MimeMessageHelper h) throws UnsupportedEncodingException, MessagingException {
        // remetente
        if (fromName != null && !fromName.isBlank()) {
            h.setFrom(new InternetAddress(from, fromName));
        } else {
            h.setFrom(from);
        }
    }

    private String buildSocialBlock(MimeMessageHelper h) {
        StringBuilder sb = new StringBuilder();
        sb.append("<table role=\"presentation\" cellspacing=\"0\" cellpadding=\"0\"><tr>");
        boolean any = false;
        any |= socialIcon(h, sb, igUrl,  "instagram", "Instagram");
        any |= socialIcon(h, sb, liUrl,  "linkedin",  "LinkedIn");
        any |= socialIcon(h, sb, ytUrl,  "youtube",   "YouTube");
        any |= socialIcon(h, sb, fcUrl,  "facebook",   "Facebook");
        any |= socialIcon(h, sb, waUrl,  "whatsapp",  "WhatsApp");
        sb.append("</tr></table>");
        return any ? sb.toString()
                : "<div style='font-family:Arial,Helvetica,sans-serif;color:#777;font-size:12px'>Siga nossas redes</div>";
    }

    private boolean socialIcon(MimeMessageHelper h, StringBuilder sb, String url, String key, String alt) {
        if (url == null || url.isBlank()) return false;
        try {
            ClassPathResource icon = new ClassPathResource("email/icons/" + key + ".png");
            String img;
            if (icon.exists()) {
                String cid = "ico_" + key;
                h.addInline(cid, icon);
                img = "<img src=\"cid:" + cid + "\" width=\"24\" height=\"24\" alt=\"" + HtmlUtils.htmlEscape(alt) + "\" style=\"display:block\">";
            } else {
                // pequeno fallback: quadradinho colorido
                img = "<span style='display:inline-block;width:24px;height:24px;background:#e5e7eb;border-radius:4px'></span>";
            }
            sb.append("<td style='padding:0 6px'><a href='").append(HtmlUtils.htmlEscape(url))
                    .append("' style='text-decoration:none'>").append(img).append("</a></td>");
            return true;
        } catch (Exception e) {
            return false;
        }
    }


}
