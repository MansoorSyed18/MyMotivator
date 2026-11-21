package com.lifegrid.dto;

public class InsightDto {

    private String id;
    private String title;
    private String message;
    private String explanation;
    private String category; // TIME_OF_DAY, MOOD_ENERGY, CONSISTENCY, TREND
    private String type;     // POSITIVE, IMPROVEMENT, NEUTRAL
    private String icon;     // sun, zap, flame, trending-up, alert-circle, check-circle, etc.

    public InsightDto() {}

    public InsightDto(String id, String title, String message, String explanation,
                      String category, String type, String icon) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.explanation = explanation;
        this.category = category;
        this.type = type;
        this.icon = icon;
    }

    public static InsightDtoBuilder builder() {
        return new InsightDtoBuilder();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public static class InsightDtoBuilder {
        private String id;
        private String title;
        private String message;
        private String explanation;
        private String category;
        private String type;
        private String icon;

        public InsightDtoBuilder id(String id) {
            this.id = id;
            return this;
        }

        public InsightDtoBuilder title(String title) {
            this.title = title;
            return this;
        }

        public InsightDtoBuilder message(String message) {
            this.message = message;
            return this;
        }

        public InsightDtoBuilder explanation(String explanation) {
            this.explanation = explanation;
            return this;
        }

        public InsightDtoBuilder category(String category) {
            this.category = category;
            return this;
        }

        public InsightDtoBuilder type(String type) {
            this.type = type;
            return this;
        }

        public InsightDtoBuilder icon(String icon) {
            this.icon = icon;
            return this;
        }

        public InsightDto build() {
            return new InsightDto(id, title, message, explanation, category, type, icon);
        }
    }
}
