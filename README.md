# Java Paint - Grupo 007

![Amongus](res/amongus.png)

## Integrantes

- Tobías Noceda ([@Tobias-Noceda](https://github.com/Tobias-Noceda))
- Tomás Raiti ([@Secreto31126](https://github.com/Secreto31126))

## Setup

Para utilizar el programa, deberá configurar la versión de JavaFX
que corresponda a su sistema operativo.

Para simplificar el proceso de instalación, se crearon dos
scripts, uno en PowerShell (Windows) y otro en Bash (Linux y macOS
arm, para utilizar x64 deberá extraerlo manualmente),
que automáticamente configuran los archivos correspondientes en
la carpeta lib.

```sh
. scripts/setup # Inicializa JavaFX
```

## Ejecutar

```sh
. scripts/start # Ejecuta la aplicación
```

## Desarrollo

El presente código fue desarrollado a partir de la fuente provista
por la cátedra, el cual incluía muchísimos errores de diseño en lo
que respecta a la programación orienta a objetos. Por ello, la
primera acción tomada por el grupo fue refactorizarlo para que
cumpla con los estándares de diseño de Java.

Se modularizó tanto como se pudo en un paso inicial con el fin de
mejorar la interpretación del código, y luego se crearon clases
e interfaces que permitieran una mejor organización del mismo.

El archivo que más se vio afectado en el proceso fue `Figures`,
el cual era una interfaz vacía. Aunque originalmente se
concibió como una interfaz, esta evolucionó en una clase
abstracta que contiene los métodos comunes a todas las figuras,
en particular los relacionados con el formato y las capas.

Al finalizar el arduo proceso de interpretación, actualización y
POOización del programa, se procedió a implementar las funcionalidades
pedidas en el enunciado. Para mantener el orden en las ramas, se
siguió la misma estructura que el indicado en el enunciado.

1. Se implementó el sistema de personalización de las figuras, el cual
   permite cambiar el color de relleno, del contorno y el tamaño del
   borde. A su vez, se desarrolló el botón que permite copiar el
   formato de una figura a otra.
   
   Dado que el código ya había sido POOizado, esta funcionalidad fue
   muy sencilla de implementar. Se creó una clase `Format` que contiene
   los atributos del formato y los métodos para copiarlos. A pesar que
   esta vería grandes inovaciones más adelante, se mantuvo la
   estructura inicial a lo largo de todo el desarrollo. Su diseño
   fue concebido para manejar más propiedades que las implementadas,
   como prueba de ello está el método setFill, el cual
   sería fácil de extener para manejar más propiedades del relleno,
   como por ejemplo la transparencia.

2. El mismo día se empezó a trabajar en el sistema de las capas. Este
   problema requería una solución más compleja, ya que se debía
   mejorar el sistema de guardado de las figuras en `CanvasState` para
   obtener resultados eficientes. Para ello, se diseñó la siguiente
   estructura de almacenamiento:

    ```ts
    {
        [layer: number]: Figure[]
    }

    // SortedMap<Integer, List<Figure>>
    ```

    Este sistema permitió hacer muy eficiente el proceso de ocultamiento
    de capas, ya que en vez de recorrer todas las figuras para
    filtrarlas, solo se tendría que recorrer las capas existentes, e
    ignorar las que no se quieren mostrar. Por el contrario, esta
    decisión hizo que el proceso de cambio de capa sea más lento, ya
    que se debe borrar la figura de la capa actual y agregarla a la
    nueva, pero se consideró una solución de compromiso que equilibraba
    la ganancia sobre la pérdida.

    Para una simplificación del proceso en el front-end, se creó la
    clase `LayerManager`, la cual permite manejar las capas de forma
    muy sencilla, y como resultado es muy fácil agregar layers nuevos a
    la UI.

3. Para finalizar, se desarrolló el sistema de línea de tiempo, que
   permite hacer y deshacer cambios hechos por el usuario. Este
   último pedido resultó ser muy complejo, lo que trajo controversias
   en las posibles soluciones del equipo. Afortunadamente, se pudo
   llegar a un consenso y se implementó el sistema de la siguiente
   manera:

   Se planteó que cada `Figure` debía administrar sus propios cambios,
   dado que todas las operaciones se ejecutaban desde ellas y no a
   través de `CanvasState`. Sin embargo, `CanvasState` debía tener
   una lista global del orden en que se modificaron las figura. Para
   que exista esta comunicación entre las figuras y el estado, se
   desarrolló la interfaz funcional `onUpdate`. Al momento de agregar
   una figura a `CanvasState`, se le asigna una función que se ejecuta
   cada vez que se modifica la figura. Esta luego se encarga de
   almacenar el cambio en una lista global, y de esta forma se puede
   avanzar y retroceder en la línea del tiempo.

   Este mismo diseño (llamado `Callbacks`) luego se utilizaría a lo
   largo de todo el código para solucionar otros escenarios símilares,
   donde se requería un callback para informar de modificaciones.
   Tales casos serían como el cambio de capa, avance o retroceso en la
   línea temporal global, o notificaciones de click en botones.

Estos tres eventos fueron los puntos de inflexión en el desarrollo del
programa. Sin embargo, también se realizaron otras mejoras a lo largo
del código, como la creación de la clase `FigureButtons`, la cual
asocia un `ToggleButton` con la figura que representa y cómo se debe
dibujar en el plano, o la librería `PaneCreator`, la que redujo
drásticamente la cantidad de código necesario para crear un menu en
el front-end, no solo reduciendo el código duplicado, pero también
mejorando la POOización del archivo `PaintPane`.

Otras nominaciones especiales son para las interfaces funcionales
`Formatter`, `Painter` y `RealisticEventHandler`, las clases
`CanonEvents` y `Point` (la cuál recibió tanto desarrollo hasta el
punto de tener un método deprecated), por último, pero no menos
importantes, los enums `Format.Change` y `FigureButtons.Buttons`.

## Desenlace

A pesar de haber lidiado con muchas complicaciones de parte de los
tipos de Java (especialmente con los generics en Enums y Records,
que son statics), se logró desarrollar un programa de forma bien
estructurada, con un código limpio y fácil de modificar gracias
a la modularización hecha con el diseño de objetos.

Dado que el grupo fue integrado por 2 participantes en vez de 3,
algunas tareas demoraron más de lo esperado. Sin embargo, la
comunicación entre los integrantes fue mucho más fluida, haciendo que
la resolución de problemas fuesen más fáciles de coinsidir, que por la
experiencia de haber hecho PI con 4 personas resultó ser un excelente
punto a favor.
