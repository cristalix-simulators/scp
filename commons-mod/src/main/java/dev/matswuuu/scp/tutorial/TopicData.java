package dev.matswuuu.scp.guide;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.util.ArrayList;
import java.util.List;

@Builder
@Value
public class TopicData {

    String title;
    String group;
    List<Page> pages;

    public static class TopicDataBuilder {

        public TopicDataBuilder() {
            pages = new ArrayList<>();
        }

        public TopicDataBuilder page(TopicData.Page page) {
            pages.add(page);
            return this;
        }

        public TopicDataBuilder page(String image, String text) {
            page(new Page(image, text));
            return this;
        }

    }

    @Value
    public static class Page {

        String image;
        String text;

    }

}
