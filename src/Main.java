import control.G_ConsultarIndice;
import control.G_EliminarIndice;
import control.G_ModificarIndice;
import dao.ConexionOracle;
import dao.DAO_Auditoria;
import dao.DAO_Expediente;
import dao.DAO_Indice;
import dao.IAuditoriaRepository;
import dao.IExpedienteRepository;
import dao.IIndiceRepository;
import dao.OracleAuditoriaRepositoryImpl;
import dao.OracleExpedienteRepositoryImpl;
import dao.OracleIndiceRepositoryImpl;
import servicio.ServiceConsultarIndice;
import servicio.ServiceCrearIndice;
import servicio.ServiceEliminarIndice;
import servicio.ServiceMantenerIndice;
import web.ApiServer;

/**
 * Punto de entrada del CRUD de "Gestión de Índice", con interfaz visual en
 * HTML/JS (carpeta webapp/) en vez de consola.
 *
 * Arquitectura por capas del proyecto SIBEJ:
 *   Presentación (HTML/JS, fuera de Java, carpeta webapp/)
 *        -> Web (ApiServer, puente HTTP)
 *        -> Control (G_) -> Servicio -> DAO -> Entidades (E_)
 *
 * Persistencia: en memoria por defecto. Si están definidas las variables de
 * entorno DB_URL, DB_USER y DB_PASSWORD, usa Oracle en su lugar (ver
 * sql/01_schema.sql y sql/02_seed.sql para crear el esquema antes de correr
 * en ese modo). Al ejecutar esta clase se levanta un servidor local; abre
 * http://localhost:8080 en el navegador.
 */
public class Main {

    public static void main(String[] args) throws Exception {

        boolean usarOracle = ConexionOracle.configurada();

        // --- Composición de capas (idéntico a la versión de consola) ---
        IExpedienteRepository daoExpediente = usarOracle ? new OracleExpedienteRepositoryImpl() : new DAO_Expediente();
        IIndiceRepository daoIndice = usarOracle ? new OracleIndiceRepositoryImpl() : new DAO_Indice();
        IAuditoriaRepository daoAuditoria = usarOracle ? new OracleAuditoriaRepositoryImpl() : new DAO_Auditoria();

        System.out.println(usarOracle
                ? "Persistencia: Oracle (" + System.getenv("DB_URL") + ")"
                : "Persistencia: en memoria (sin base de datos)");

        ServiceCrearIndice serviceCrear = new ServiceCrearIndice();
        ServiceMantenerIndice serviceMantener = new ServiceMantenerIndice();
        ServiceConsultarIndice serviceConsultar = new ServiceConsultarIndice();
        ServiceEliminarIndice serviceEliminar = new ServiceEliminarIndice();

        G_ModificarIndice gModificar = new G_ModificarIndice(daoExpediente, daoIndice, serviceCrear, serviceMantener);
        G_ConsultarIndice gConsultar = new G_ConsultarIndice(daoIndice, daoExpediente, serviceConsultar);
        G_EliminarIndice gEliminar = new G_EliminarIndice(daoIndice, daoAuditoria, serviceEliminar);

        // --- Levantar el servidor web ---
        ApiServer server = new ApiServer(gModificar, gConsultar, gEliminar, daoExpediente, daoAuditoria);
        server.iniciar(8080);

        System.out.println("Abre tu navegador en: http://localhost:8080");
        System.out.println("(Ctrl+C en esta consola para detener el servidor)");
    }
}
