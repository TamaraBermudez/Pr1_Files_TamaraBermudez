package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Amount;
import model.Product;
import model.Amount;
import model.Employee;

public class DaoImplJDBC implements Dao {
	Connection connection;
	//aqui declaro el metodo de abajo para que funcione: 
	private static final ArrayList<Employee> SEED_EMPLOYEES = new ArrayList<>();

	static {
        SEED_EMPLOYEES.add(new Employee(1, "Tamara", "1234"));
        SEED_EMPLOYEES.add(new Employee(2, "Blanca", "5678"));
        SEED_EMPLOYEES.add(new Employee(3, "Yessamin", "9999"));
    }
		
	
	@Override
	public void connect() {
		// Define connection parameters
		String url = "jdbc:mysql://localhost:3306/shop";
		String user = "root";
		String pass = "";
		try {
			this.connection = DriverManager.getConnection(url, user, pass);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	@Override
	public void disconnect() {
		// TODO Auto-generated method stub
		if (connection != null) {
			try {
				connection.close();
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		
	}

	@Override
	public Employee getEmployee(int employeeId, String password) {
		Employee employee = null;
		String query = "select * from employee where employeeId= ? and password = ? ";
		
		try (PreparedStatement ps = connection.prepareStatement(query)) { 
    		ps.setInt(1,employeeId);
    	  	ps.setString(2,password);
    	  	//System.out.println(ps.toString());
            try (ResultSet rs = ps.executeQuery()) {
            	if (rs.next()) {
            		employee = new Employee(rs.getInt(1), rs.getString(2), rs.getString(3));
            	}
            }
        } catch (SQLException e) {
			// in case error in SQL
			e.printStackTrace();
		}
    	return employee;
	}
	
	//Buscar por id
	public Employee getEmployeeById(int employeeId) {

        Employee employee = null;

        String query = "SELECT * FROM employee WHERE employeeId = ?";

        try (PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, employeeId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    employee = new Employee(
                        rs.getInt("employeeId"),
                        rs.getString("name"),
                        rs.getString("password")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return employee;
    }
	
	// Crear
	public void addEmployee(Employee employee) {

        String query = "INSERT INTO employee (employeeId, name, password) VALUES (?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, employee.getEmployeeId());
            ps.setString(2, employee.getName());
            ps.setString(3, employee.getPassword());

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
	
	// Update
	public void updateEmployee(Employee employee) {

        String query = "UPDATE employee SET name = ?, password = ? WHERE employeeId = ?";

        try (PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, employee.getName());
            ps.setString(2, employee.getPassword());
            ps.setInt(3, employee.getEmployeeId());

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
	
	// Eliminar 
	public void deleteEmployee(int employeeId) {

        String query = "DELETE FROM employee WHERE employeeId = ?";

        try (PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, employeeId);

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
	
	// el Seed
	public ArrayList<Employee> seedEmployee() throws SQLException {

        ArrayList<Employee> created = new ArrayList<>();

        String createTable = "CREATE TABLE IF NOT EXISTS employee ("
                + "employeeId INT NOT NULL PRIMARY KEY, "
                + "name VARCHAR(100) NOT NULL, "
                + "password VARCHAR(100) NOT NULL)";

        String insert = "INSERT IGNORE INTO employee "
                + "(employeeId, name, password) VALUES (?, ?, ?)";

        // Crear tabla
        try (Statement st = connection.createStatement()) {
            st.executeUpdate(createTable);
        }

        // Insertar empleados
        try (PreparedStatement ps = connection.prepareStatement(insert)) {

            for (Employee employee : SEED_EMPLOYEES) {

                ps.setInt(1, employee.getEmployeeId());
                ps.setString(2, employee.getName());
                ps.setString(3, employee.getPassword());

                if (ps.executeUpdate() == 1) {
                    created.add(getEmployeeById(employee.getEmployeeId()));
                }
            }
        }

        return created;
    }
	
	// Los metodos de el archivo Dao.java
	//Escribi el getInventory para: 
	
	//este metodo comprueba si hay conexion
	private boolean isConnected() {
		if (connection == null) {
			System.out.println("No hay conexion con la base de datos");
			return false;
		}
		return true;
	}
	
	
	//lee la tabla inventory y devuelve la lista de productos 
	@Override
	public List<Product> getInventory() {
		
		ArrayList<Product> inventory = new ArrayList<>();
		String query = "SELECT * FROM inventory";
		try(Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(query)){
			
			while(rs.next()) {
				int id = rs.getInt("id");
				String name = rs.getString("name");
				double wholesalerPrice = rs.getDouble("wholesalerPrice");
				boolean available = rs.getBoolean("available");
				int stock = rs.getInt("stock");
				
				
				Amount amountWholesaler = new Amount(wholesalerPrice);
				Product product = new Product(id, name, amountWholesaler, available, stock);
				inventory.add(product);
			}
		}catch (SQLException e) {
			System.out.println("Error loading from database " + e.getMessage());
		}
		
		return inventory;

	} 
	
	//este metodo comprueba si hay conexion
	private boolean isConnected() {
		if (connection == null) {
			System.out.println("No hay conexion con la base de datos");
			return false;
		}
		return true;
	}
	
	
	//lee la tabla inventory y devuelve la lista de productos 
	@Override
	public List<Product> getInventory() {
		ArrayList<Product> inventory = new ArrayList<>();
		if (!isConnected()) {
			return inventory;
		}

		String query = "SELECT id, name, wholesalerPrice, available, stock FROM inventory";

		try (PreparedStatement ps = connection.prepareStatement(query);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				Product product = new Product(
						rs.getString("name"),
						new Amount(rs.getDouble("wholesalerPrice")),
						rs.getBoolean("available"),
						rs.getInt("stock"));
				// el id lo ponemos el de la base de datos, no el del contador
				product.setId(rs.getInt("id"));
				inventory.add(product);
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return inventory;
		} 
	
	//inserta todo el inventario en historical_inventory 
	@Override
	public boolean writeInventory(List<Product> inventory) {
		if (!isConnected()) {
			return false;
		}

		String insert = "INSERT INTO historical_inventory "
				+ "(id_product, name, wholesalerPrice, available, stock, created_at) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";

		// la misma fecha para todos los productos de esta exportacion
		Timestamp now = Timestamp.valueOf(LocalDateTime.now());

		try (PreparedStatement ps = connection.prepareStatement(insert)) {
			//o se guardan todos o ninguno
			connection.setAutoCommit(false);

			for (Product product : inventory) {
				ps.setInt(1, product.getId());
				ps.setString(2, product.getName());
				ps.setDouble(3, product.getWholesalerPrice().getValue());
				ps.setBoolean(4, product.isAvailable());
				ps.setInt(5, product.getStock());
				ps.setTimestamp(6, now);
				ps.executeUpdate();
			}

			connection.commit();
			return true;

		} catch (SQLException e) {
			e.printStackTrace();
			try {
				connection.rollback();
			} catch (SQLException e2) {
				e2.printStackTrace();
			}
			return false;

		} finally {
			try {
				connection.setAutoCommit(true);
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	
	
	@Override
	public void addProduct(Product product) {
		if (!isConnected()) {
			return;
		}

		String query = "INSERT INTO inventory (name, wholesalerPrice, available, stock) VALUES (?, ?, ?, ?)";

		try (PreparedStatement ps = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

			ps.setString(1, product.getName());
			ps.setDouble(2, product.getWholesalerPrice().getValue());
			ps.setBoolean(3, product.isAvailable());
			ps.setInt(4, product.getStock());
			ps.executeUpdate();

			try (ResultSet keys = ps.getGeneratedKeys()) {
				if (keys.next()) {
					product.setId(keys.getInt(1));
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	
	@Override
	public void updateProduct(Product product) {
		if (!isConnected()) {
			return;
		}

		String query = "UPDATE inventory SET name = ?, wholesalerPrice = ?, available = ?, stock = ? WHERE id = ?";

		try (PreparedStatement ps = connection.prepareStatement(query)) {

			ps.setString(1, product.getName());
			ps.setDouble(2, product.getWholesalerPrice().getValue());
			ps.setBoolean(3, product.isAvailable());
			ps.setInt(4, product.getStock());
			ps.setInt(5, product.getId());
			ps.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	@Override
	public void deleteProduct(int productId) {
		if (!isConnected()) {
			return;
		}

		String query = "DELETE FROM inventory WHERE id = ?";

		try (PreparedStatement ps = connection.prepareStatement(query)) {

			ps.setInt(1, productId);
			ps.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
}

