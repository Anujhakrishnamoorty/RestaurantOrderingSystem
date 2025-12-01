package restaurant.system.model;

import java.sql.Timestamp;

public class Order {
 private int id;
 private int customerId;
 private Integer staffId;
 private String status;
 private double total;
 private Timestamp createdAt;
 private String notes;

 // Constructors, getters, and setters
 public Order() {}

 public Order(int id, int customerId, Integer staffId, String status, 
             double total, Timestamp createdAt, String notes) {
     this.id = id;
     this.customerId = customerId;
     this.staffId = staffId;
     this.status = status;
     this.total = total;
     this.createdAt = createdAt;
     this.notes = notes;
 }
 public Order(int id, int customerId, String status, 
		 double total, Timestamp createdAt) {
	 this.id = id;
	 this.customerId = customerId;
	 this.status = status;
	 this.total = total;
	 this.createdAt = createdAt;
 }

 // Getters and setters for all fields...
 public int getId() { return id; }
 public void setId(int id) { this.id = id; }
 public int getCustomerId() { return customerId; }
 public void setCustomerId(int customerId) { this.customerId = customerId; }
 public Integer getStaffId() { return staffId; }
 public void setStaffId(Integer staffId) { this.staffId = staffId; }
 public String getStatus() { return status; }
 public void setStatus(String status) { this.status = status; }
 public double getTotal() { return total; }
 public void setTotal(double total) { this.total = total; }
 public Timestamp getCreatedAt() { return createdAt; }
 public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
 public String getNotes() { return notes; }
 public void setNotes(String notes) { this.notes = notes; }
}
