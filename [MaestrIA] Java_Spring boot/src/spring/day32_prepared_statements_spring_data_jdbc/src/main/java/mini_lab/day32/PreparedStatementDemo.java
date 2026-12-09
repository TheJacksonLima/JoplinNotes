package mini_lab.day32;

import org.jfl.domain.Payment;
import org.jfl.domain.PaymentMethod;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;

public class PreparedStatementDemo {

    private static final String URL = "jdbc:h2:mem:day32";

    public static void main(String[] args)
            throws SQLException {

        try (Connection connection = DriverManager.getConnection( URL, "sa", "" )) {
            createTable(connection);
            insertPayment(connection, 1L, new Payment(new BigDecimal("100.00"), PaymentMethod.PIX));
            insertPayment(connection, 2L, new Payment(new BigDecimal("500.00"), PaymentMethod.CREDIT_CARD));
            findById(connection, 1L).ifPresent(System.out::println);
            findById(connection, 2L).ifPresent(System.out::println);

            insertPaymentsAtomically(
                                    connection,
                                   3L,
                                    new Payment( new BigDecimal("300.00"),PaymentMethod.PIX ),
                                   4L,
                                    new Payment( new BigDecimal("400.00"), PaymentMethod.CREDIT_CARD )
            );

            System.out.println(findById(connection, 3L));
            System.out.println(findById(connection, 4L));
        }
    }

    private static void createTable(Connection connection) throws SQLException {

        try (Statement statement = connection.createStatement()) {

            statement.execute("""
                    create table payment (
                        id bigint primary key,
                        amount decimal(19, 2) not null,
                        method varchar(30) not null
                    )
                    """);
        }
    }

    private static void insertPayment( Connection connection, long id, Payment payment) throws SQLException {

        String sql = """
                insert into payment (id, amount, method)
                values (?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setBigDecimal(2, payment.getAmount());
            ps.setString(3, payment.getMethod().name());
            ps.executeUpdate();
        }
    }

    private static Optional<Payment> findById( Connection connection, long id) throws SQLException {

        String sql = """
                select amount, method
                from payment
                where id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return Optional.of(
                            new Payment(
                                    rs.getBigDecimal("amount"),
                                    PaymentMethod.valueOf(
                                            rs.getString("method")
                                    )
                            )
                    );
                }

                return Optional.empty();
            }
        }
    }

    private static void insertPaymentsAtomically(Connection connection, long firstId, Payment firstPayment, long secondId, Payment secondPayment) throws SQLException {

        connection.setAutoCommit(false);

        try {

            insertPayment(connection, firstId, firstPayment);
            insertPayment(connection, secondId, secondPayment);
            connection.commit();

        } catch (SQLException | RuntimeException ex) {
            connection.rollback();
            throw ex;
        }

        connection.setAutoCommit(true);
    }
}