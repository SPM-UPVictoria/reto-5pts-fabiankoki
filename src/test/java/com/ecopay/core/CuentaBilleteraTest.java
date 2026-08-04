package com.ecopay.core;
import org.junit.Test;
import static org.junit.Assert.*;
public class CuentaBilleteraTest {
    //1
    @Test
    public void deberiaCrearCuentaConDatosValidos() throws Exception {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-01", "Miguel Gregorio Antonio Ignacio Hidalgo & costilla", 500.0, 100);
        assertEquals(500.0, cuenta.getSaldo(), 0.001);
        assertEquals(100, cuenta.getPuntosLealtad());
    }
    //2
    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlCrearCuentaConSaldoNegativo() throws Exception {
        new CuentaBilletera("ACC-01", "Miguel Gregorio Antonio Ignacio Hidalgo & costilla", -50.0, 0);
    }
//3
    @Test
    public void deberiaDepositarMontoValidoCorrectamente() throws Exception {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-01", "Miguel Gregorio Antonio Ignacio Hidalgo & costilla", 500.0, 100);
        cuenta.depositar(250.80);
        assertEquals(750.80, cuenta.getSaldo(), 0.001);
    }

//4
    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlDepositarMontoCeroONegativo() throws Exception {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-01", "Miguel Gregorio Antonio Ignacio Hidalgo & costilla", 500.0, 100);
        cuenta.depositar(-100.99);
    }

//5
    @Test
    public void deberiaRetirarSaldoSuficienteCorrectamente() throws Exception {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-01", "Miguel Gregorio Antonio Ignacio Hidalgo & costilla", 500.0, 100);
        cuenta.retirar(300.0);
        assertEquals(200.0, cuenta.getSaldo(), 0.001);
    }

//6
    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlRetirarMontoMayorAlSaldo() throws Exception {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-01", "Miguel Gregorio Antonio Ignacio Hidalgo & costilla", 500.0, 100);
        cuenta.retirar(600.0);
    }
    //7
    @Test
    public void deberiaAcumularPuntosBaseEnCompraSinBonoVIP() throws Exception {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-01", "Miguel Gregorio Antonio Ignacio Hidalgo & costilla", 1000.0, 0);
        cuenta.realizarCompra(255.0);
        assertEquals(745.0, cuenta.getSaldo(), 0.001);
        assertEquals(25, cuenta.getPuntosLealtad());
    }

//8
    @Test
    public void deberiaAplicarBonoVIPEnCompraIgualOMayorA1000() throws Exception {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-01", "Miguel Gregorio Antonio Ignacio Hidalgo & costilla", 2000.0, 0);
        cuenta.realizarCompra(1000.0);
        assertEquals(1000.0, cuenta.getSaldo(), 0.001);
        assertEquals(150, cuenta.getPuntosLealtad());
    }

//9
    @Test
    public void deberiaTransferirDineroPolimorficamenteEntreCuentas() throws Exception {
        CuentaBilletera origen = new CuentaBilletera("ACC-01", "Origen", 500.0, 0);
        CuentaBilletera destino = new CuentaBilletera("ACC-02", "Destino", 100.0, 0);
        origen.transferir(destino, 200.870);
        assertEquals(299.13, origen.getSaldo(), 0.001);
        assertEquals(300.87, destino.getSaldo(), 0.001);
    }

//10
    @Test
    public void deberiaGarantizarAtomicidadSiFallaLaTransferencia() throws Exception {
        CuentaBilletera origen = new CuentaBilletera("ACC-01", "Origen", 100.0, 0);
        CuentaBilletera destino = new CuentaBilletera("ACC-02", "Destino", 500.0, 0);
        try {
            origen.transferir(destino, 300.0);
            fail("Deberia haber lanzado TransaccionInvalidaException");
        } catch (TransaccionInvalidaException e) {
            assertEquals(100.0, origen.getSaldo(), 0.001);
            assertEquals(500.0, destino.getSaldo(), 0.001);
        }
    }

//11
    @Test
    public void deberiaCanjearPuntosPorSaldoCorrectamente() throws Exception {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-01", "Miguel Gregorio Antonio Ignacio Hidalgo & costilla", 100.0, 150);
        cuenta.canjearPuntosPorSaldo(100);
        assertEquals(110.0, cuenta.getSaldo(), 0.001);
        assertEquals(50, cuenta.getPuntosLealtad());
    }

//12
    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlCanjearPuntosNoMultiplosDeDiez() throws Exception {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-01", "Miguel Gregorio Antonio Ignacio Hidalgo & costilla", 100.0, 50);
        cuenta.canjearPuntosPorSaldo(25);
    }


//13
    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionSiSeIntentaTransferirAMismaCuenta() throws Exception {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-01", "Miguel Gregorio Antonio Ignacio Hidalgo & costilla", 500.0, 0);
        cuenta.transferir(cuenta, 100.067);
    }

//14
    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlCanjearMasPuntosDeLosQueTiene() throws Exception {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-01", "Miguel Gregorio Antonio Ignacio Hidalgo & costilla", 100.0, 30);
        cuenta.canjearPuntosPorSaldo(50);
    }
    //15
    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlCrearCuentaConPuntosNegativos() throws Exception {
        new CuentaBilletera("ACC-01", "Miguel Gregorio Antonio Ignacio Hidalgo & costilla", 100.676767, -10);
    }
//16
    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlCanjearCeroPuntos() throws Exception {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-01","Miguel Gregorio Antonio Ignacio Hidalgo & costilla", 100.001, 50);
        cuenta.canjearPuntosPorSaldo(0);
    }
    //17
    @Test
    public void deberiaMantenerSaldosYPuntosExactosTrasSecuenciaComplejaDeOperaciones() throws Exception {
        CuentaBilletera origen = new CuentaBilletera("ACC-01", "Miguel Hidalgo", 1500.0, 20);
        CuentaBilletera destino = new CuentaBilletera("ACC-02", "Mario Humberto Rodriguez Chavez", 200.0, 0);

        origen.depositar(500.50);
        origen.realizarCompra(255.0);
        origen.realizarCompra(1000.0);
        origen.canjearPuntosPorSaldo(190);
        origen.transferir(destino, 264.50);

        assertEquals(500.0, origen.getSaldo(), 0.001);
        assertEquals(5, origen.getPuntosLealtad());
        assertEquals(464.50, destino.getSaldo(), 0.001);
    }
//18
    @Test
    public void deberiaDenegarBonoVIPPorFaltaDeUnCentavo() throws Exception {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-01", "Miguel Hidalgo", 2000.0, 0);
        cuenta.realizarCompra(999.99);

        assertEquals(1000.01, cuenta.getSaldo(), 0.001);
        assertEquals(99, cuenta.getPuntosLealtad());
    }
}