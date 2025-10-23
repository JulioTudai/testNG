package test.java.repositoryTest;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import tdv.teclasunidos.entities.EdadInvalidaException;
import tdv.teclasunidos.entities.NombreMuyLargoException;
import tdv.teclasunidos.entities.Socio;
import tdv.teclasunidos.repositories.SocioRepository;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SocioRepositoryTestNG {

    private SocioRepository repository;

    // socio1 y socio2 ya no necesitan ser estáticos ni
    // definirse en un @BeforeClass, los proveerá el DataProvider.

    @BeforeMethod
    public void limpiarRepositorio() {
        // Antes de cada test, limpiamos el repositorio
        repository = new SocioRepository();
    }

    @DataProvider(name = "providerDesdeCSV")
    public Object[][] providerSociosDesdeCSV() throws IOException {
        System.out.println("DataProvider: Leyendo desde CSV...");
        List<Object[]> lineas = new ArrayList<>();

        // Ubicación estándar del archivo en un proyecto Maven/Gradle
        // IntelliJ lo encontrará automáticamente si está en src/test/resources
        String rutaArchivo = "src/test/resources/socios_validos.csv";

        // Usamos try-with-resources (Java 7+) para que cierre el archivo automáticamente
        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                // Separamos los campos por la coma
                String[] campos = linea.split(",");

                // Creamos el array de objetos para esta fila del test
                // ¡Importante! Parseamos la edad (campos[1]) a Integer
                lineas.add(new Object[] {
                        campos[0],                      // nombre (String)
                        Integer.parseInt(campos[1]),  // edad (int)
                        campos[2],                      // direccion (String)
                        campos[3]                       // dni (String)
                });
            }
        }

        // Convertimos la Lista a un Object[][] que TestNG espera
        return lineas.toArray(new Object[0][]);
    }

    // --- TEST que usa el DataProvider del CSV ---

    // Usamos el MISMO método de test que antes, pero le decimos
    // que use el nuevo DataProvider.
    @Test(dataProvider = "providerDesdeCSV")
    public void testAgregarYBuscarSocioDesdeCSV(String nombre, int edad, String direccion, String dni) throws Exception {
        System.out.println("Ejecutando test (CSV) para DNI: " + dni);

        // 1. Crear socio
        Socio socio = new Socio(nombre, edad, direccion, dni);

        // 2. Agregar al repo
        repository.agregar(socio);

        // 3. Buscar y verificar
        Socio obtenido = repository.buscarPorDni(dni);
        Assert.assertNotNull(obtenido);
        Assert.assertEquals(obtenido.getNombre(), nombre);
        Assert.assertEquals(obtenido.getEdad(), edad);
    }

    // --- TEST DE LISTADO ---
    @Test
    public void testListarSocios() throws Exception {
        System.out.println("Ejecutando testListarSocios");
        repository.agregar(new Socio("Juan", 30, "Calle 1", "123"));
        repository.agregar(new Socio("Maria", 25, "Calle 2", "456"));

        List<Socio> lista = repository.listar();
        Assert.assertEquals(lista.size(), 2);
    }

    // --- TEST DE ELIMINACION ---
    @Test(dataProvider = "providerDesdeCSV")
    public void testEliminarSocio(String nombre, int edad, String direccion, String dni)throws Exception{

        System.out.println("Ejecutando testEliminarSocio");

        Socio socio = new Socio(nombre, edad, direccion, dni);
        repository.eliminar(dni);
        Assert.assertNull(repository.buscarPorDni(dni));
    }

    /*@Test
    public void testEliminarSocio() throws Exception {
        System.out.println("Ejecutando testEliminarSocio");
        repository.agregar(new Socio("Juan", 30, "Calle 1", "123"));

        repository.eliminar("123");
        Assert.assertNull(repository.buscarPorDni("123"));
    }

     */

    // --- TEST DE ACTUALIZACION ---

    @Test(dataProvider = "providerDesdeCSV")
    public void testeActualizarSocioCVS(String nombre, int edad, String direccion, String dni)throws Exception{

        System.out.println("ejecutando actualiarSocio");

        repository.agregar(new Socio(nombre, edad, direccion, dni));

        Socio socioActualizado = new Socio(nombre+"asd", edad+2, direccion, dni);
        repository.actualizar(socioActualizado);
        Socio obtenido = repository.buscarPorDni(dni);

        Assert.assertEquals(socioActualizado.getNombre(), obtenido.getNombre());
        Assert.assertEquals(socioActualizado.getEdad(), obtenido.getEdad());
    }
    @Test
    public void testActualizarSocio() throws Exception {
        System.out.println("Ejecutando testActualizarSocio");
        repository.agregar(new Socio("Juan", 30, "Calle 1", "123"));

        Socio socioActualizado = new Socio("Juan Carlos", 31, "Calle 1 bis", "123");
        repository.actualizar(socioActualizado);

        Socio obtenido = repository.buscarPorDni("123");
        Assert.assertEquals(obtenido.getNombre(), "Juan Carlos");
        Assert.assertEquals(obtenido.getEdad(), 31);
    }

    // --- TEST DE EXCEPCIONES (Mejorado con DataProviders) ---

    @DataProvider(name = "edadesInvalidasProvider")
    public Object[][] providerEdadesInvalidas() {
        return new Object[][] {
                { -1 },
                { 101 },
                { 150 }
        };
    }

    @Test(dataProvider = "edadesInvalidasProvider", expectedExceptions = EdadInvalidaException.class)
    public void testEdadInvalidaException(int edad) throws Exception {
        System.out.println("Probando edad inválida: " + edad);
        new Socio("Pedro", edad, "Calle 4", "890");
    }

    @Test(expectedExceptions = NombreMuyLargoException.class)
    public void testNombreMuyLargoException() throws Exception {
        System.out.println("Probando nombre largo");
        new Socio("Este es un nombre con más de cincuenta y un caracteres exactamente para probar la excepción", 30, "Calle 3", "789");
    }
}
