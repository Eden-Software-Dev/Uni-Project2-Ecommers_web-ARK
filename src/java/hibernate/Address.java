package hibernate;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "address")
public class Address implements Serializable{

    @Id
    @Column(name = "id")
    private int id;
    @Column(name = "title", length = 45, nullable = false)
    private String title;
    @Column(name = "first_name", length = 45, nullable = false)
    private String firstName;
    @Column(name = "last_name", length = 45, nullable = false)
    private String lastName;
    @Column(name = "line1", length = 45, nullable = false)
    private String line1;
    @Column(name = "line2", length = 45)
    private String line2;
    @Column(name = "mobile1", length = 10, nullable = false)
    private String mobile1;
    @Column(name = "mobile2", length = 10)
    private String mobile2;
    @Column(name = "address_default", length = 1, nullable = false)
    private int addrDefault;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    @ManyToOne
    @JoinColumn(name = "city_id")
    private City city;
    
    public Address(){}
    
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLine1() {
        return line1;
    }

    public void setLine1(String line1) {
        this.line1 = line1;
    }

    public String getLine2() {
        return line2;
    }

    public void setLine2(String line2) {
        this.line2 = line2;
    }

    public String getMobile1() {
        return mobile1;
    }

    public void setMobile1(String mobile) {
        this.mobile1 = mobile;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public City getCity() {
        return city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public String getMobile2() {
        return mobile2;
    }

    public void setMobile2(String mobile2) {
        this.mobile2 = mobile2;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public int getAddrDefault() {
        return addrDefault;
    }

    public void setAddrDefault(int addrDefault) {
        this.addrDefault = addrDefault;
    }
    
}
