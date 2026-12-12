package edu.uio.controlgastos.gastofijo.repository;

import edu.uio.controlgastos.gastofijo.exception.AccesoDatosException;
import edu.uio.controlgastos.gastofijo.model.Frecuencia;
import edu.uio.controlgastos.gastofijo.model.GastoFijo;
import edu.uio.controlgastos.gastofijo.model.MedioPago;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.stereotype.Repository;

/**
 * Guarda los gastos fijos en PostgreSQL con <b>JDBC puro</b>: se escribe el SQL a mano,
 * se pasan los valores con {@link PreparedStatement} (los {@code ?}, que evitan la inyección SQL)
 * y cada fila del {@link ResultSet} se convierte en un {@link GastoFijo} con sus setters.
 * Todos los recursos se cierran solos con try-with-resources.
 */
@Repository
public class JdbcGastoFijoRepository implements GastoFijoRepository {

    private static final String SELECT =
            "SELECT id, usuario_id, nombre, monto, frecuencia, medio_pago, proximo_pago FROM gastos_fijos";

    private final DataSource dataSource;

    /**
     * Spring entrega el DataSource (el pool de conexiones) configurado en application.properties.
     * Se envuelve en {@link TransactionAwareDataSourceProxy} para que, si ya hay una transacción
     * abierta (por ejemplo, la de crear cuenta, que usa JPA), {@code getConnection()} devuelva esa
     * misma conexión y vea sus cambios aún sin confirmar. Sin transacción funciona igual que antes.
     */
    public JdbcGastoFijoRepository(DataSource dataSource) {
        this.dataSource = new TransactionAwareDataSourceProxy(dataSource);
    }

    @Override
    public List<GastoFijo> listarPorUsuario(Long usuarioId) {
        String sql = SELECT + " WHERE usuario_id = ? ORDER BY proximo_pago, id";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setLong(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                List<GastoFijo> gastos = new ArrayList<>();
                while (rs.next()) {
                    gastos.add(mapear(rs));
                }
                return gastos;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron listar los gastos fijos", e);
        }
    }

    @Override
    public Optional<GastoFijo> buscarPorId(Long usuarioId, Long id) {
        // Se filtra también por usuario: el gasto fijo de otra persona "no existe" para este usuario.
        String sql = SELECT + " WHERE id = ? AND usuario_id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo buscar el gasto fijo " + id, e);
        }
    }

    @Override
    public boolean existeNombre(Long usuarioId, String nombre) {
        String sql = "SELECT EXISTS (SELECT 1 FROM gastos_fijos WHERE usuario_id = ? AND LOWER(nombre) = LOWER(?))";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setLong(1, usuarioId);
            ps.setString(2, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo verificar el nombre del gasto fijo", e);
        }
    }

    @Override
    public GastoFijo guardar(GastoFijo gastoFijo) {
        // RETURNING id: PostgreSQL devuelve el id que acaba de generar (BIGSERIAL).
        String sql = "INSERT INTO gastos_fijos (usuario_id, nombre, monto, frecuencia, medio_pago, proximo_pago) "
                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setLong(1, gastoFijo.getUsuarioId());
            ps.setString(2, gastoFijo.getNombre());
            ps.setBigDecimal(3, gastoFijo.getMonto());
            ps.setString(4, gastoFijo.getFrecuencia().name());   // el enum se guarda como texto: 'MENSUAL'
            ps.setString(5, gastoFijo.getMedioPago().name());
            ps.setObject(6, gastoFijo.getProximoPago());          // LocalDate → DATE
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                gastoFijo.setId(rs.getLong(1));
                return gastoFijo;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar el gasto fijo", e);
        }
    }

    @Override
    public int asignarSinDueno(Long usuarioId) {
        String sql = "UPDATE gastos_fijos SET usuario_id = ? WHERE usuario_id IS NULL";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setLong(1, usuarioId);
            return ps.executeUpdate(); // cuántas filas cambiaron
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron asignar los gastos fijos sin dueño", e);
        }
    }

    // Convierte la fila actual del ResultSet en un JavaBean GastoFijo.
    private static GastoFijo mapear(ResultSet rs) throws SQLException {
        GastoFijo gastoFijo = new GastoFijo();
        gastoFijo.setId(rs.getLong("id"));
        gastoFijo.setUsuarioId(rs.getObject("usuario_id", Long.class)); // getObject respeta el null
        gastoFijo.setNombre(rs.getString("nombre"));
        gastoFijo.setMonto(rs.getBigDecimal("monto"));
        gastoFijo.setFrecuencia(Frecuencia.valueOf(rs.getString("frecuencia")));
        gastoFijo.setMedioPago(MedioPago.valueOf(rs.getString("medio_pago")));
        gastoFijo.setProximoPago(rs.getObject("proximo_pago", LocalDate.class));
        return gastoFijo;
    }
}
