package DAO;

import annotation.TableField;
import annotation.TableName;

@TableName("user")
public class User {
    @TableField("id")
    int Id;
    @TableField("name")
    String Name;

    public int getId() {
        return Id;
    }

    public void setId(int id) {
        Id = id;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }
}
