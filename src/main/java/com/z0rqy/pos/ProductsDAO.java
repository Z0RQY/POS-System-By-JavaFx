package com.z0rqy.pos;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;

public class ProductsDAO {

    private HashMap<String, Integer> productCountOnTheTable = new HashMap<>();

    public boolean addProduct(String productQrCodeField, String productNameField, String productPriceField, String productCountField) throws SQLException{
        try(Connection connection = DriverManager.getConnection("jdbc:sqlite:databases/products.db");
        PreparedStatement ps = connection.prepareStatement("insert into products(code, name, price, count) values(?,?,?,?)");){
            ps.setString(1, productQrCodeField);
            ps.setString(2, productNameField);
            ps.setDouble(3, Double.parseDouble(productPriceField));
            ps.setInt(4, Integer.parseInt(productCountField));
            return ps.executeUpdate() > 0;
        }
    }

    public ArrayList<String> getProductByQrCode(String qrCodeField) throws Exception{
        try(Connection connection = DriverManager.getConnection("jdbc:sqlite:databases/products.db");
            PreparedStatement ps = connection.prepareStatement("select * from products where code = ?");){
            ps.setString(1, qrCodeField);
            ResultSet rs = ps.executeQuery();
            ArrayList<String> list = new ArrayList<>();
            if (rs.next()) {
                if(rs.getInt("count") > 0){
                    String prdctcode = rs.getString("code");
                    list.add(prdctcode);
                    list.add(rs.getString("name"));
                    list.add(String.valueOf(rs.getDouble("price")));
                    if (productCountOnTheTable.containsKey(rs.getString("code"))) {
                        if(rs.getInt("count") > productCountOnTheTable.get(prdctcode)){
                            productCountOnTheTable.replace(prdctcode, productCountOnTheTable.get(prdctcode) + 1);
                            list.add(prdctcode);
                            list.add(productCountOnTheTable.get(prdctcode).toString());
                            return list;
                        }else{
                            throw new Exception("You Can't Add More Of This Product!");
                        }
                    }else{
                        list.add(String.valueOf(1));
                        productCountOnTheTable.put(prdctcode, 1);
                        return list;
                    }
                }else{
                    throw new Exception("We Dont Have This Product Right Now!");
                }
            }else{
                throw new IllegalArgumentException("We Couldn't Find The Product With That QR Code!");
            }
        }
    }

    public boolean updateProduct(String code, String name, String price, String count, Products product) throws SQLException{
        try(Connection connection = DriverManager.getConnection("jdbc:sqlite:databases/products.db");
        PreparedStatement ps = connection.prepareStatement("update products set code = ?, name = ?, price = ?, count = ? where code = ?");){
            ps.setString(1, code);
            ps.setString(2, name);
            ps.setDouble(3, Double.parseDouble(price));
            ps.setInt(4, Integer.parseInt(count));
            ps.setString(5, product.getSimplePropertyCode().getValue());
            if(ps.executeUpdate() > 0) {
                product.setCode(code);
                product.setName(name);
                product.setPrice(Double.parseDouble(price));
                product.setCount(Integer.parseInt(count));
                return true;
            }else
                return false;
        }
    }

    public boolean deleteProduct(String code) throws SQLException{
        try(Connection connection = DriverManager.getConnection("jdbc:sqlite:databases/products.db");
        PreparedStatement ps = connection.prepareStatement("delete from products where code = ?");){
            ps.setString(1, code);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean checkOut(ArrayList<Products> table, ArrayList<Products> table2) throws SQLException{
        try(Connection connection = DriverManager.getConnection("jdbc:sqlite:databases/products.db");
        PreparedStatement ps = connection.prepareStatement("update products set count = count - ? where code = ?");){
            for(Products product : table) {
                ps.setInt(1, product.getSimplePropertyCount().getValue());
                ps.setString(2, product.getSimplePropertyCode().getValue());
                ps.addBatch();
                for (Products invProduct : table2) {
                    if (invProduct.getSimplePropertyCode().getValue().equals(product.getSimplePropertyCode().getValue())) {
                        int currentStock = invProduct.getSimplePropertyCount().getValue();
                        invProduct.setCount(currentStock - product.getSimplePropertyCount().getValue());
                        break;
                    }
                }
            }
            for (int i : ps.executeBatch()){
                if(i == 0)
                    return false;
            }
            productCountOnTheTable.clear();
            return true;
        }
    }

    public void removeProductFromMap(String code){
        productCountOnTheTable.remove(code);
    }

}