package com.openlibing.platformrelease.common.utils;

import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.safety.Safelist;
import org.jsoup.select.Elements;

/**
 * 富文本防御xss攻击
 *
 * @author chentao
 * @since: 2023/6/29 16:00
 */
public class DefenseXssUtil {
    /**
     * 富文本防止xss攻击转义
     *
     * @param str      富文本
     * @param safelist html标签、属性白名单
     * @return 转义后的富文本
     */
    public static String htmlStr(String str, Safelist safelist) {
        String contentStr = str;
        if (StringUtils.isBlank(contentStr)) {
            return contentStr;
        }
        // 将原始字段按照标签分割
        Document doc = Jsoup.parse(contentStr);
        Elements elements = doc.body().children();
        // 非html格式:不含html任何标签
        if (elements == null || elements.size() == 0) {
            return contentStr;
        }
        // 如果白名单为空，则取默认的数据
        if (safelist == null) {
            safelist = Safelist.basicWithImages();
            safelist.removeTags("script");
        }
        // 使用 Jsoup 进行过滤，将不符合白名单的标签和属性移除
        String safeHtml = Jsoup.clean(contentStr, safelist);
        // 按照白名单过滤后的数据进行按照Html标签分割
        Document safeDoc = Jsoup.parse(safeHtml);
        Elements safeElements = safeDoc.body().children();
        int index = -1;
        StringBuffer stringBuffer = new StringBuffer();
        for (Element safeElement : safeElements) {
            String safeTag = safeElement.tagName();
            while (true) {
                index = index + 1;
                if (index >= elements.size()) {
                    break;
                }
                Element element = elements.get(index);
                String tag = element.tagName();
                if (safeTag.equals(tag)) { // 进行标签过滤后的与现有标签一致，则判断为一致
                    stringBuffer.append(safeElement.outerHtml());
                    break;
                } else {
                    // 使用 StringEscapeUtils 转义特殊字符
                    String elementStr = StringEscapeUtils.escapeHtml4(element.outerHtml());
                    stringBuffer.append(elementStr);
                }
            }
        }
        // elements的长度会>=safeElements；所以如果最后有非白名单的标签，需要转义后拼接
        if (index < elements.size() - 1) {
            while (true) {
                index = index + 1;
                if (index >= elements.size()) {
                    break;
                }
                Element element = elements.get(index);
                // 使用 StringEscapeUtils 转义特殊字符
                String elementStr = StringEscapeUtils.escapeHtml4(element.outerHtml());
                stringBuffer.append(elementStr);
            }
        }
        return stringBuffer.toString();
    }

    /**
     * 项目自定义html白名单标签
     *
     * @return 白名单
     */
    public static Safelist getSafeList() {
        // 定义白名单，只允许部分安全的 HTML 标签和属性通过
        return Safelist.basicWithImages().addTags("p", "em", "strong", "br", "u", "s", "blockquote", "li", "ol", "ul",
                "h1", "h2", "h3", "h4", "h5", "h6", "span", "div", "img", "b", "strike", "table", "tbody", "thead", "tr", "th", "td", "pre", "code", "a")
            .addAttributes("p", "class", "style")
            .addAttributes("em", "class", "style")
            .addAttributes("strong", "class", "style")
            .addAttributes("br", "class", "style")
            .addAttributes("u", "class", "style")
            .addAttributes("s", "class", "style")
            .addAttributes("blockquote", "class", "style")
            .addAttributes("li", "class", "style")
            .addAttributes("ol", "class", "style")
            .addAttributes("ul", "class", "style")
            .addAttributes("h1", "class", "style")
            .addAttributes("h2", "class", "style")
            .addAttributes("h3", "class", "style")
            .addAttributes("h4", "class", "style")
            .addAttributes("h5", "class", "style")
            .addAttributes("h6", "class", "style")
            .addAttributes("span", "class", "style")
            .addAttributes("div", "class", "style")
            .addAttributes("img", "class", "style", "src")
            .addAttributes("b", "class", "style")
            .addAttributes("strike", "class", "style")
            .addAttributes("table", "class", "style", "border")
            .addAttributes("tbody", "class", "style")
            .addAttributes("thead", "class", "style")
            .addAttributes("tr", "class", "style")
            .addAttributes("th", "class", "style")
            .addAttributes("td", "class", "style")
            .addAttributes("pre", "class", "style")
            .addAttributes("code", "class", "style")
            .addEnforcedAttribute("a", "rel", "noopener noreferrer") // a标签强制添加rel="noopener noreferrer"属性
            .removeProtocols("img", "src", "http", "https"); // 去除掉img中src以http或者https开头的限制
    }
}
