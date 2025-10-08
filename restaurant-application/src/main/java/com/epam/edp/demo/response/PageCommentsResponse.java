package com.epam.edp.demo.response;

import com.epam.edp.demo.dto.Pageable;
import com.epam.edp.demo.dto.Sort;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public record PageCommentsResponse(int totalPages, int totalElements, Integer size, List<CommentResponse> content, Integer number, Sort sort, boolean first, boolean last, int numberOfElements, Pageable pageable, boolean empty) {

    public static PageCommentsResponse fromJSON(JSONObject object) {

        JSONArray content = object.getJSONArray("content");
        List<JSONObject> objects = new ArrayList<>();
        for(Object o:content)
            objects.add((JSONObject) o);
        return new PageCommentsResponse(
                object.getInt("totalPages"),
                object.getInt("totalElements"),
                object.getInt("size"),
                objects.stream().map(CommentResponse::fromJSON).toList(),
                object.getInt("number"),
                (Sort) object.get("sort"),
                object.getBoolean("first"),
                object.getBoolean("last"),
                object.getInt("numberOfElements"),
                (Pageable) object.get("pageable"),
                object.getBoolean("empty")
        );
    }
}
