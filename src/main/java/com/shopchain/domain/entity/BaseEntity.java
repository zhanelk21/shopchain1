package com.shopchain.domain.entity;

import java.util.Objects;

/** Барлық сущностьтердің базалық (абстрактілі) класы: бірегей идентификаторды инкапсуляциялайды. */
public abstract class BaseEntity {
    private Long id;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public boolean isNew() { return id == null; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity other = (BaseEntity) o;
        return id != null && id.equals(other.id);
    }
    @Override public int hashCode() { return Objects.hash(getClass(), id); }
}
