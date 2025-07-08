package com.happytails.springserver.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.sql.Date;

@Entity
@Table(name = "rating")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Rating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "date")
    Date dateOfRate;
    @Column(name = "rate")
    Integer rating;
    @Column(name = "comment")
    String comment;
    @NotNull
    @Column(name = "employee_id")
    Long employeeId;
    @NotNull
    @Column(name = "client_id")
    Long clientId;
//    @Column(name = "one")
//    private int one;
//    @Column(name = "two")
//    private int two;
//    @Column(name = "three")
//    private int three;
//    @Column(name = "four")
//    private int four;
//    @Column(name = "five")
//    private int five;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "employee_id", referencedColumnName = "id", insertable = false, updatable = false)
    private Employee employeeRating;
}
