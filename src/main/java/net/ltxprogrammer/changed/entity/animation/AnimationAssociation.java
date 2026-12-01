package net.ltxprogrammer.changed.entity.animation;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.resources.ResourceLocation;

public class AnimationAssociation {
    private final AnimationCategory category;
    private final ResourceLocation name;
    private final JsonObject criteria;

    public AnimationAssociation(AnimationCategory category, ResourceLocation name, JsonObject criteria) {
        this.category = category;
        this.name = name;
        this.criteria = criteria;
    }

    public AnimationCategory getCategory() {
        return this.category;
    }

    public ResourceLocation getName() {
        return this.name;
    }

    public JsonObject getCriteria() {
        return this.criteria;
    }

    private Optional<JsonElement> getField(ResourceLocation field) {
        return Optional.ofNullable(this.criteria.get(field.toString()));
    }

    private Optional<Stream<JsonElement>> getFieldSet(ResourceLocation field) {
        return Optional.ofNullable(this.criteria.get(field.toString()))
            .map(element -> element.isJsonArray() ? StreamSupport.stream(element.getAsJsonArray().spliterator(), false) : Stream.of(element));
    }

    public AnimationAssociation.Match fieldEqualsResourceLocation(ResourceLocation field, ResourceLocation value) {
        return this.getField(field)
            .map(JsonElement::getAsString)
            .map(ResourceLocation::tryParse)
            .map(value::equals)
            .map(AnimationAssociation.Match::fromBoolean)
            .orElse(AnimationAssociation.Match.DEFAULT);
    }

    public AnimationAssociation.Match fieldEqualsString(ResourceLocation field, String value) {
        return this.getField(field)
            .map(JsonElement::getAsString)
            .map(value::equals)
            .map(AnimationAssociation.Match::fromBoolean)
            .orElse(AnimationAssociation.Match.DEFAULT);
    }

    public AnimationAssociation.Match fieldContainsResourceLocation(ResourceLocation field, ResourceLocation value) {
        return this.getFieldSet(field)
            .map(stream -> stream.map(JsonElement::getAsString).map(ResourceLocation::tryParse).anyMatch(value::equals))
            .map(AnimationAssociation.Match::fromBoolean)
            .orElse(AnimationAssociation.Match.DEFAULT);
    }

    public AnimationAssociation.Match fieldContainsString(ResourceLocation field, String value) {
        return this.getFieldSet(field)
            .map(stream -> stream.map(JsonElement::getAsString).anyMatch(value::equals))
            .map(AnimationAssociation.Match::fromBoolean)
            .orElse(AnimationAssociation.Match.DEFAULT);
    }

    public AnimationAssociation.Match fieldEqualsInt(ResourceLocation field, int value) {
        return this.getField(field)
            .map(JsonElement::getAsInt)
            .map(i -> i == value)
            .map(AnimationAssociation.Match::fromBoolean)
            .orElse(AnimationAssociation.Match.DEFAULT);
    }

    public AnimationAssociation.Match fieldEqualsFloat(ResourceLocation field, float value) {
        return this.getField(field)
            .map(JsonElement::getAsFloat)
            .map(i -> i == value)
            .map(AnimationAssociation.Match::fromBoolean)
            .orElse(AnimationAssociation.Match.DEFAULT);
    }

    public enum Match {
        ALLOW,
        DEFAULT,
        DENY;

        public static AnimationAssociation.Match fromBoolean(boolean result) {
            return result ? ALLOW : DENY;
        }

        public AnimationAssociation.Match and(Supplier<AnimationAssociation.Match> condition) {
            return this == DENY ? DENY : condition.get();
        }
    }
}
