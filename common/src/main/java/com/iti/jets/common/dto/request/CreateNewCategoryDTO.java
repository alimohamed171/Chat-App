package com.iti.jets.common.dto.request;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

public class CreateNewCategoryDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int ownerId;
    private List<Integer> membersIds;
    private String categoryName;

    public CreateNewCategoryDTO(int ownerId, List<Integer> membersIds, String categoryName) {
        this.ownerId = ownerId;
        this.membersIds = membersIds;
        this.categoryName = categoryName;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public List<Integer> getMembersIds() {
        return membersIds;
    }

    public void setMembersIds(List<Integer> membersIds) {
        this.membersIds = membersIds;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    @Override
    public String toString() {
        return "CreateNewCategoryDTO{" +
                "ownerId=" + ownerId +
                ", membersIds=" + membersIds +
                ", categoryName='" + categoryName + '\'' +
                '}';
    }
}
