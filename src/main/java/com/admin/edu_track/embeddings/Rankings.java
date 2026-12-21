package com.admin.edu_track.embeddings;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class Rankings {

    @Column(name = "class_rank", nullable = false)
    private int classRank;

    @Column(name = "school_rank", nullable = false)
    private int schoolRank;

    @Column(name = "district_rank", nullable = false)
    private int districtRank;

    @Column(name = "city_rank", nullable = false)
    private int cityRank;
}