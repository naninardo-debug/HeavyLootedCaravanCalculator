# Análisis de Repartición de Materiales (HeavyLootedCaravan)

## Objetivo
Desarrollar un programa que, mediante entrada por consola interactiva, reciba la cantidad total de materiales recaudados en la semana por el clan para luego distribuirlos entre los jugadores participantes de forma diaria de acuerdo a los roles de cada uno.

## Sistema de Reserva Diaria
1. El sistema solicita la cantidad total de **materiales recaudados en la semana**.
2. Ese material semanal se divide equitativamente entre los 7 días (Calculando el *Material Diario*).
3. Se define un límite máximo u objetivo de reparto llamado `MAX_LIMIT_MAT_DAY`, que se calcula dinámicamente como la **mitad del Material Diario** (`dailyMaterials / 2`). 
4. Esta mitad funciona como la **Reserva a repartir (`pool`)** máxima entre los participantes que entraron ese día. La otra mitad que no entra a la distribución diaria va asegurada directamente al balance del **Clan**.

## Reglas de Repartición Diaria (Mecánica "Conquest Sweep")
- El programa iterará cada uno de los 7 días solicitando la cantidad de participantes y qué tipo de rol efectuaron.
- Las **porciones base** asignadas inicialmente a cada jugador se calculan dividiendo: `Reserva Diaria del día / Número de Participantes registrados ese día`.
- **Modificadores por Rol**:
    - **`CONQUEST`** (Conquista Pvp): Multiplicador **1/1**. (Obtiene el 100% de su porción base).
    - **`CONQUEST_PVE`** (Conquista PvE): Multiplicador **1/2**. (Obtiene la mitad (50%) de su porción base).
    - **`DEFENSE`** (Defensa): Multiplicador **1/24**. (Obtiene una veinticuatroava parte de su porción base).
    
- **Liquidación de excedentes (Sweep)**: Dado que los jugadores pasivos o semi-activos (`CONQUEST_PVE` y `DEFENSE`) fracasan lógicamente en consumir toda la porción base que se les separó inicialmente en la memoria, dejan material sin asignar o "vacante" en la reserva. 
  Ese material sobrante de la reserva *NO se desecha al Clan inmediatamente*. En su lugar, es barrido (sweep) y repartido a partes iguales **exclusivamente** entre los jugadores que ostentaron el rango `CONQUEST` íntegro durante ese día.
  
- Si, por el contrario, en ese día no hubiera estado involucrado ningún jugador de rol `CONQUEST` para recolectar esos restos pasivos, entonces sí, el remanente total se engloba y se inyecta completo al fondo del **Clan**.

## Resultados Esperados (Output)
- Se devuelve una lista final con los **Participantes** y el total acumulativo individual de su repartición de materiales aglomerada a lo largo de toda esa semana.
- Se devuelve el total matemático de los **Materiales sobrantes para el Clan**.
  