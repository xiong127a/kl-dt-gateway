package com.zb.kl.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @date 2024/9/11 14:55
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class NodeView implements Serializable {
    @Serial
    private static final long serialVersionUID = -3174530820720989766L;

    private String entityCode;

    private String entityName;

    private List<EntityNode> children;

    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @Data
    public static class EntityNode implements Serializable{
        @Serial
        private static final long serialVersionUID = 8067409117382853370L;

        private String entityId;

        private String entityCode;

        private String entityName;

        private String relationTwinId;
        private String relationTwinCode;

        private String relationCode;

        private String relationName;

        private Boolean isNextStep;
    }
}

