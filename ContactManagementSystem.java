import java.io.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Contact Management System
 * A CLI-based application for managing contacts with file-based persistence.
 */
public class ContactManagementSystem {
    private static final String DATA_FILE = "contacts.dat";
    private List<Contact> contacts;
    private Scanner scanner;
    
    public ContactManagementSystem() {
        this.contacts = new ArrayList<>();
        this.scanner = new Scanner(System.in);
        loadContacts();
    }
    
    public static void main(String[] args) {
        ContactManagementSystem system = new ContactManagementSystem();
        system.run();
    }
    
    public void run() {
        System.out.println("=".repeat(60));
        System.out.println("CONTACT MANAGEMENT SYSTEM");
        System.out.println("=".repeat(60));
        
        while (true) {
            showMainMenu();
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    addContact();
                    break;
                case "2":
                    viewAllContacts();
                    break;
                case "3":
                    searchContact();
                    break;
                case "4":
                    updateContact();
                    break;
                case "5":
                    deleteContact();
                    break;
                case "6":
                    viewFavorites();
                    break;
                case "7":
                    saveContacts();
                    System.out.println("\nThank you for using Contact Management System!");
                    return;
                default:
                    System.out.println("\nInvalid choice. Please try again.");
            }
        }
    }
    
    private void showMainMenu() {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("MAIN MENU");
        System.out.println("-".repeat(60));
        System.out.println("1. Add Contact");
        System.out.println("2. View All Contacts");
        System.out.println("3. Search Contact");
        System.out.println("4. Update Contact");
        System.out.println("5. Delete Contact");
        System.out.println("6. View Favorites");
        System.out.println("7. Exit");
        System.out.print("\nEnter your choice: ");
    }
    
    private void addContact() {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("ADD CONTACT");
        System.out.println("-".repeat(60));
        
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name is required");
            return;
        }
        
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        if (phone.isEmpty()) {
            System.out.println("Phone number is required");
            return;
        }
        
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        
        System.out.print("Address: ");
        String address = scanner.nextLine().trim();
        
        System.out.print("Company: ");
        String company = scanner.nextLine().trim();
        
        System.out.print("Add to favorites? (y/n): ");
        boolean favorite = scanner.nextLine().trim().toLowerCase().equals("y");
        
        Contact contact = new Contact(name, phone, email, address, company, favorite);
        contacts.add(contact);
        saveContacts();
        
        System.out.println("\nContact added successfully!");
    }
    
    private void viewAllContacts() {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("ALL CONTACTS");
        System.out.println("-".repeat(60));
        
        if (contacts.isEmpty()) {
            System.out.println("\nNo contacts found");
            return;
        }
        
        // Sort by name
        contacts.sort(Comparator.comparing(Contact::getName));
        
        System.out.printf("\n%-4s %-20s %-15s %-25s %-10s%n", 
                         "No.", "Name", "Phone", "Email", "Favorite");
        System.out.println("-".repeat(60));
        
        for (int i = 0; i < contacts.size(); i++) {
            Contact c = contacts.get(i);
            System.out.printf("%-4d %-20s %-15s %-25s %-10s%n",
                             i + 1,
                             truncateString(c.getName(), 20),
                             truncateString(c.getPhone(), 15),
                             truncateString(c.getEmail(), 25),
                             c.isFavorite() ? "Fav" : "");
        }
        System.out.println("-".repeat(60));
    }
    
    private void searchContact() {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("SEARCH CONTACT");
        System.out.println("-".repeat(60));
        
        System.out.print("Enter name or phone to search: ");
        String query = scanner.nextLine().trim().toLowerCase();
        
        if (query.isEmpty()) {
            System.out.println("Search query cannot be empty");
            return;
        }
        
        List<Contact> results = new ArrayList<>();
        for (Contact contact : contacts) {
            if (contact.getName().toLowerCase().contains(query) ||
                contact.getPhone().contains(query) ||
                contact.getEmail().toLowerCase().contains(query)) {
                results.add(contact);
            }
        }
        
        if (results.isEmpty()) {
            System.out.println("\nNo contacts found matching '" + query + "'");
            return;
        }
        
        System.out.println("\n" + "-".repeat(60));
        System.out.println("SEARCH RESULTS (" + results.size() + " found)");
        System.out.println("-".repeat(60));
        
        for (Contact c : results) {
            displayContact(c);
        }
    }
    
    private void updateContact() {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("UPDATE CONTACT");
        System.out.println("-".repeat(60));
        
        viewAllContacts();
        
        if (contacts.isEmpty()) {
            return;
        }
        
        System.out.print("\nEnter contact number to update (or 0 to cancel): ");
        int index;
        try {
            index = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (index < 0) {
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input");
            return;
        }
        
        if (index < 0 || index >= contacts.size()) {
            System.out.println("Contact not found");
            return;
        }
        
        Contact contact = contacts.get(index);
        System.out.println("\nCurrent contact details:");
        displayContact(contact);
        
        System.out.println("\nEnter new details (leave empty to keep current):");
        
        System.out.print("Name (" + contact.getName() + "): ");
        String name = scanner.nextLine().trim();
        if (!name.isEmpty()) {
            contact.setName(name);
        }
        
        System.out.print("Phone (" + contact.getPhone() + "): ");
        String phone = scanner.nextLine().trim();
        if (!phone.isEmpty()) {
            contact.setPhone(phone);
        }
        
        System.out.print("Email (" + contact.getEmail() + "): ");
        String email = scanner.nextLine().trim();
        if (!email.isEmpty()) {
            contact.setEmail(email);
        }
        
        System.out.print("Address (" + contact.getAddress() + "): ");
        String address = scanner.nextLine().trim();
        if (!address.isEmpty()) {
            contact.setAddress(address);
        }
        
        System.out.print("Company (" + contact.getCompany() + "): ");
        String company = scanner.nextLine().trim();
        if (!company.isEmpty()) {
            contact.setCompany(company);
        }
        
        System.out.print("Favorite (" + (contact.isFavorite() ? "y" : "n") + "): ");
        String fav = scanner.nextLine().trim().toLowerCase();
        if (!fav.isEmpty()) {
            contact.setFavorite(fav.equals("y"));
        }
        
        contact.setUpdatedAt(LocalDateTime.now());
        saveContacts();
        
        System.out.println("\nContact updated successfully!");
    }
    
    private void deleteContact() {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("DELETE CONTACT");
        System.out.println("-".repeat(60));
        
        viewAllContacts();
        
        if (contacts.isEmpty()) {
            return;
        }
        
        System.out.print("\nEnter contact number to delete (or 0 to cancel): ");
        int index;
        try {
            index = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (index < 0) {
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input");
            return;
        }
        
        if (index < 0 || index >= contacts.size()) {
            System.out.println("Contact not found");
            return;
        }
        
        Contact contact = contacts.get(index);
        System.out.println("\nContact to delete:");
        displayContact(contact);
        
        System.out.print("\nAre you sure you want to delete this contact? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if (confirm.equals("y")) {
            contacts.remove(index);
            saveContacts();
            System.out.println("\nContact deleted successfully!");
        } else {
            System.out.println("\nDeletion cancelled");
        }
    }
    
    private void viewFavorites() {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("FAVORITE CONTACTS");
        System.out.println("-".repeat(60));
        
        List<Contact> favorites = new ArrayList<>();
        for (Contact c : contacts) {
            if (c.isFavorite()) {
                favorites.add(c);
            }
        }
        
        if (favorites.isEmpty()) {
            System.out.println("\nNo favorite contacts yet");
            return;
        }
        
        favorites.sort(Comparator.comparing(Contact::getName));
        
        for (Contact c : favorites) {
            displayContact(c);
            System.out.println();
        }
    }
    
    private void displayContact(Contact contact) {
        System.out.println("-".repeat(40));
        System.out.println("Name: " + contact.getName() + 
                          (contact.isFavorite() ? " Fav" : ""));
        System.out.println("Phone: " + contact.getPhone());
        if (!contact.getEmail().isEmpty()) {
            System.out.println("Email: " + contact.getEmail());
        }
        if (!contact.getAddress().isEmpty()) {
            System.out.println("Address: " + contact.getAddress());
        }
        if (!contact.getCompany().isEmpty()) {
            System.out.println("Company: " + contact.getCompany());
        }
        System.out.println("Created: " + formatDateTime(contact.getCreatedAt()));
        if (contact.getUpdatedAt() != null) {
            System.out.println("Updated: " + formatDateTime(contact.getUpdatedAt()));
        }
        System.out.println("-".repeat(40));
    }
    
    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
    
    private String truncateString(String str, int length) {
        if (str.length() <= length) {
            return str;
        }
        return str.substring(0, length - 3) + "...";
    }
    
    @SuppressWarnings("unchecked")
    private void loadContacts() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            contacts = (List<Contact>) ois.readObject();
            System.out.println("Loaded " + contacts.size() + " contacts");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading contacts: " + e.getMessage());
        }
    }
    
    private void saveContacts() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(contacts);
        } catch (IOException e) {
            System.out.println("Error saving contacts: " + e.getMessage());
        }
    }
}

/**
 * Contact class representing a contact entry
 */
class Contact implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String name;
    private String phone;
    private String email;
    private String address;
    private String company;
    private boolean favorite;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public Contact(String name, String phone, String email, String address, 
                   String company, boolean favorite) {
        this.name = name;
        this.phone = phone;
        this.email = email != null ? email : "";
        this.address = address != null ? address : "";
        this.company = company != null ? company : "";
        this.favorite = favorite;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    
    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}