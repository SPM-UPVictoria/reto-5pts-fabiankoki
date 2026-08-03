package com.ecopay.core;

public class CuentaBilletera extends CuentaBase implements OperableLealtad {
    private int puntosLealtad;

    public CuentaBilletera(String numeroCuenta, String titular, double saldoInicial, int puntosIniciales) throws TransaccionInvalidaException {
        super(numeroCuenta, titular, saldoInicial);
        if (puntosIniciales < 0) {
            throw new TransaccionInvalidaException("Los puntos iniciales no pueden ser negativos.");
        }
        this.puntosLealtad = puntosIniciales;
    }

    @Override
    public void depositar(double monto) throws TransaccionInvalidaException {
        if (monto <= 0.0) {
            throw new TransaccionInvalidaException("El monto a depositar debe ser mayor a cero.");
        }
        this.saldo += monto;
    }

    @Override
    public void retirar(double monto) throws TransaccionInvalidaException {
        if (monto <= 0.0) {
            throw new TransaccionInvalidaException("El monto a retirar debe ser mayor a cero.");
        }
        if (monto > this.saldo) {
            throw new TransaccionInvalidaException("Saldo insuficiente.");
        }
        this.saldo -= monto;
    }

    @Override
    public int calcularPuntosBase(double monto) throws TransaccionInvalidaException {
        if (monto <= 0.0) {
            throw new TransaccionInvalidaException("El monto debe ser positivo para calcular puntos.");
        }
        return (int) (monto / 10.0);
    }

    @Override
    public int calcularBonoVIP(double monto) {
        if (monto >= 1000.0) {
            return 50;
        }
        return 0;
    }

    public void realizarCompra(double monto) throws TransaccionInvalidaException {
        retirar(monto); // Valida saldo y monto positivo internamente
        int puntosBase = calcularPuntosBase(monto);
        int bonoVIP = calcularBonoVIP(monto);
        this.puntosLealtad += (puntosBase + bonoVIP);
    }

    public void transferir(CuentaBase cuentaDestino, double monto) throws TransaccionInvalidaException {
        if (cuentaDestino == null) {
            throw new TransaccionInvalidaException("La cuenta destino no puede ser nula.");
        }
        if (this == cuentaDestino) {
            throw new TransaccionInvalidaException("No se puede transferir a la misma cuenta.");
        }
        // Atomicidad: Retiramos primero de la cuenta origen para validar que tenga fondos.
        // Si falla el retiro, se lanza la excepción y NO se ejecuta el depósito en la cuenta destino.
        this.retirar(monto);
        cuentaDestino.depositar(monto);
    }

    @Override
    public void canjearPuntosPorSaldo(int puntosACanjear) throws TransaccionInvalidaException {
        if (puntosACanjear <= 0) {
            throw new TransaccionInvalidaException("La cantidad de puntos a canjear debe ser mayor a cero.");
        }
        if (puntosACanjear % 10 != 0) {
            throw new TransaccionInvalidaException("Solo se pueden canjear puntos en múltiplos de 10.");
        }
        if (puntosACanjear > this.puntosLealtad) {
            throw new TransaccionInvalidaException("No posee la cantidad de puntos solicitada.");
        }

        double saldoAbonado = puntosACanjear / 10.0;
        this.puntosLealtad -= puntosACanjear;
        this.saldo += saldoAbonado;
    }

    public int getPuntosLealtad() {
        return puntosLealtad;
    }
}