package com.z0rqy.pos;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;

public class UIController extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(UIController.class.getResource("UI.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);
        stage.setTitle("POS");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    @FXML
    TabPane mainPane;
    @FXML
    Button addProductButton, deleteButton, editButton, checkOutButton, removeFromTheTable;
    @FXML
    TextField qrCodeField, productQrCodeField, productNameField, productPriceField, productCountField;
    @FXML
    TableView<Products> table;
    @FXML
    TableView<Products> table2;
    @FXML
    TableColumn<Products, String> productNameCol, inventoryProductName;
    @FXML
    TableColumn<Products, Double> productPriceCol, inventoryProductPrice;
    @FXML
    TableColumn<Products, Integer> productCountCol, inventoryProductCount;
    @FXML
    Label checkOutLabel;

     ProductsDAO productsDAO = new ProductsDAO();

    private void showAlert(String message, Alert.AlertType type){
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private Products addRow(){
        try {
            ArrayList<String> list = productsDAO.getProductByQrCode(qrCodeField.getText());
            qrCodeField.clear();
            if(list != null &&list.size() < 5 && !list.isEmpty()){
                Products product = new Products(list.get(0), list.get(1), Double.parseDouble(list.get(2)), Integer.parseInt(list.get(3)));
                return product;
            }else if(list != null && list.size() == 5){
                updateTheRow(list.get(3), Integer.parseInt(list.get(4)));
                return null;
            }else{
                return null;
            }
        }catch (Exception e){
            showAlert(e.getMessage(), Alert.AlertType.ERROR);
            qrCodeField.clear();
            return null;
        }
    }

    private void getDataForInventory(){
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:databases/products.db");
             PreparedStatement ps = connection.prepareStatement("select * from products");
             ResultSet rs = ps.executeQuery();){
            while (rs.next()){
                Products product = new Products(rs.getString("code"), rs.getString("name"), rs.getDouble("price"), rs.getInt("count"));
                table2.getItems().add(product);
            }
        }catch (SQLException sqle){
            showAlert(sqle.toString(), Alert.AlertType.ERROR);
        }
    }
    private void initElements(){
        Platform.runLater(() -> qrCodeField.requestFocus());
        productNameCol.setCellValueFactory(name -> name.getValue().getSimplePropertyName());
        productPriceCol.setCellValueFactory(price -> price.getValue().getSimplePropertyPrice().asObject());
        productCountCol.setCellValueFactory(count -> count.getValue().getSimplePropertyCount().asObject());
        inventoryProductName.setCellValueFactory(name -> name.getValue().getSimplePropertyName());
        inventoryProductPrice.setCellValueFactory(price -> price.getValue().getSimplePropertyPrice().asObject());
        inventoryProductCount.setCellValueFactory(count -> count.getValue().getSimplePropertyCount().asObject());
        getDataForInventory();
    }

    private void updateTheCheckOutPrice(){
        double price = 0;
        for (Products product : table.getItems()){
            price += product.getSimplePropertyPrice().getValue() * product.getSimplePropertyCount().get();
        }
        checkOutLabel.setText("Price : "+String.valueOf(price));
    }
    private void updateTheRow(String prdctcode, int newCount){
        for(Products product : table.getItems()){
            if(product.getSimplePropertyCode().getValue().equals(prdctcode)){
                product.setCount(newCount);
                return;
            }
        }
    }

    public void initialize(){
        initElements();
        qrCodeField.setOnAction(event -> {
            Products product = addRow();
            if(product != null){
                table.getItems().add(product);
                qrCodeField.clear();
            }
            updateTheCheckOutPrice();
        });

        addProductButton.setOnMouseClicked(event -> {
            if(!productQrCodeField.getText().isEmpty() && !productNameField.getText().isEmpty() &&
                    !productPriceField.getText().isEmpty() && !productCountField.getText().isEmpty()){
                if(productPriceField.getText().matches("^[0-9]+(\\.[0-9]+)?$") && productCountField.getText().matches("\\d+")){
                    try {
                        if(productsDAO.addProduct(productQrCodeField.getText(), productNameField.getText(), productPriceField.getText(), productCountField.getText())){
                            productCountField.setText("");
                            productPriceField.setText("");
                            productNameField.setText("");
                            productQrCodeField.setText("");
                            showAlert("The Product Added Successfully On The Inventory!", Alert.AlertType.INFORMATION);
                            table2.getItems().clear();
                            getDataForInventory();
                        }else
                            showAlert("Product Didn't Insert Into The Database! Try Again", Alert.AlertType.ERROR);
                    }catch(SQLException sqle){
                        showAlert(sqle.toString(), Alert.AlertType.ERROR);
                    }
                }else{
                    showAlert("Product Price And Product Count Must Be Numbers!", Alert.AlertType.ERROR);
                }
            }else{
                showAlert("Please Complete All The Product Fields To Insert It!", Alert.AlertType.ERROR);
            }
        });

        deleteButton.setOnMouseClicked(event -> {
                int rowIndex = table2.getSelectionModel().getSelectedIndex();
                if(rowIndex > -1){
                    try{
                        if(productsDAO.deleteProduct(table2.getItems().get(rowIndex).getSimplePropertyCode().getValue())) {
                            showAlert("The Product Deleted Successfully From The Inventory!", Alert.AlertType.INFORMATION);
                            table2.getItems().remove(rowIndex);
                        }else
                            showAlert("Product Didn't Deleted From The Database! Try Again", Alert.AlertType.ERROR);
                    }catch (SQLException sqle){
                        showAlert(sqle.toString(), Alert.AlertType.ERROR);
                    }
                }else
                    showAlert("Please Select A Row First!", Alert.AlertType.ERROR);
        });

        editButton.setOnMouseClicked(event -> {
            if(table2.getSelectionModel().getSelectedIndex() > -1){
                Products product = table2.getSelectionModel().getSelectedItem();
                Dialog<ButtonType> dialog = new Dialog<>();
                dialog.setTitle("Update Product");
                dialog.setHeaderText(null);

                ButtonType saveButton = new ButtonType("Save Changes", ButtonBar.ButtonData.OK_DONE);
                dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

                GridPane grid = new GridPane();
                grid.setHgap(10);
                grid.setVgap(10);

                TextField code = new TextField(product.getSimplePropertyCode().getValue());
                TextField name = new TextField(product.getSimplePropertyName().getValue());
                TextField price = new TextField(product.getSimplePropertyPrice().getValue().toString());
                TextField count = new TextField(product.getSimplePropertyCount().getValue().toString());

                grid.add(new Label("QR Code : "), 0, 0);
                grid.add(code, 1, 0);
                grid.add(new Label("Product Name : "), 0, 1);
                grid.add(name, 1, 1);
                grid.add(new Label("Product Price : "), 0, 2);
                grid.add(price, 1, 2);
                grid.add(new Label("Product Count : "), 0, 3);
                grid.add(count, 1, 3);

                dialog.getDialogPane().setContent(grid);

                dialog.showAndWait().ifPresent(response -> {
                    if(response == saveButton){
                        if(!code.getText().equals(product.getSimplePropertyCode().getValue()) ||
                                !name.getText().equals(product.getSimplePropertyName().getValue()) ||
                                !price.getText().equals(product.getSimplePropertyPrice().getValue().toString()) ||
                                !count.getText().equals(product.getSimplePropertyCount().getValue().toString())){
                            try{
                                if(productsDAO.updateProduct(code.getText(), name.getText(), price.getText(), count.getText(), product))
                                    showAlert("Product Updated Successfully!", Alert.AlertType.INFORMATION);
                                else
                                    showAlert("Product Didn't Updated! Please Try Again", Alert.AlertType.ERROR);
                            }catch(SQLException sqle){
                                showAlert(sqle.toString(), Alert.AlertType.ERROR);
                            }
                        }
                    }
                });
            }else
                showAlert("Please Select A Row First!", Alert.AlertType.ERROR);
        });

        checkOutButton.setOnMouseClicked(event -> {
            if(!table.getItems().isEmpty()){
                ArrayList<Products> obj = new ArrayList<>();
                ArrayList<Products> obj2 = new ArrayList<>();
                obj.addAll(table.getItems());
                obj2.addAll(table2.getItems());
                try {
                    if(productsDAO.checkOut(obj, obj2)){
                        showAlert("Checkout Successfully!", Alert.AlertType.INFORMATION);
                    }else{
                        showAlert("Checkout Didn't Go Right! Please Try Again", Alert.AlertType.INFORMATION);
                    }
                }catch (SQLException sqle){
                    showAlert(sqle.toString(), Alert.AlertType.ERROR);
                }
                table.getItems().clear();
                qrCodeField.requestFocus();
                checkOutLabel.setText("Price : 0.0");
            }else{
                showAlert("Please Add Products First!", Alert.AlertType.ERROR);
            }
        });

        removeFromTheTable.setOnMouseClicked(event -> {
            if(table.getSelectionModel().getSelectedIndex() > -1){
                productsDAO.removeProductFromMap(table.getItems().get(table.getSelectionModel().getSelectedIndex()).getSimplePropertyCode().getValue());
                table.getItems().remove(table.getSelectionModel().getSelectedIndex());
                updateTheCheckOutPrice();
            }else
                showAlert("Please Select A Row First!", Alert.AlertType.ERROR);
        });

    }
}