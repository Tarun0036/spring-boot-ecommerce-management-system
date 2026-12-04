package com.amal.ecommerce.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories")
public class Category
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,unique = true, length = 500)
    private String name;

    @Column(length = 500)
    private String description;

    @JsonIgnore
    //it prevents infinite recursion caused by our product category relation.
    @OneToMany(mappedBy = "category")
    //@OneToMany: One category can have many products.
    //mappedBy = "category": The category field in the Product entity owns the relationship.
    private List<Product> produts = new ArrayList<>();

    public Category()
    {

    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getName()
    {
        return name;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public String getDescription()
    {
        return description;
    }

    public void setProduts(List<Product> produts) {
        this.produts = produts;
    }

    public List<Product> getProduts()
    {
        return produts;
    }
}
