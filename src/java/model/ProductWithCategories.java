package model;

import hibernate.Category;
import hibernate.Product;
import hibernate.ProductHasCategory;
import java.io.Serializable;
import java.util.ArrayList;

/**
 *
 * @author madus
 */
public class ProductWithCategories implements Serializable{
    private Product product;
    private ArrayList<Category> category;

    public ProductWithCategories(){}
    
    public ProductWithCategories(Product product, ArrayList<Category> category){
        this.product = product;
        this.category = category;
    }
    
    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public ArrayList<Category> getCategory() {
        return category;
    }

    public void setCategory(ArrayList<Category> category) {
        this.category = category;
    }



}
