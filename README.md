# The AMAX module.

AMAX is calculation engine. The module is build on LMAX Disruptor.

## Implemented Functions (Lower or Upper Case)

| Function | Function Alias | Title             | # of arguments | Example               |
| -------- | -------------  | ----------------- | -------------- | --------------------- |
| SUM      | plus, add      | Addition          | 2+             | #SUM( #I1, #I2, 100 ) |
| SUBTRACT | minus          | Subtract          | 2+             | #SUBTRACT( #I1, #I2 ) |
| MULTIPLY | product, mult  | Multiply          | 2+             | #MULT( #I1, #I2, 10 ) |
| DIVIDE   | div, divd      | Divide            | 2              | #DIVD( #I1, #I2 )     |
| AVG      | avr, mean      | Average           | 2+             | #AVR( #I1, #I2, #I3 ) |
| MAX      | max            | Maximum           | 1+             | #MAX( #I1, #I2 )      |
| MIN      | min            | Minimum           | 1+             | #MIN( #I1, #I2 )      |
| SQRT     | sqrt           | Square root       | 1              | #SQRT( #I1 )          |
| PERCENT  | percent        | Percent           | 2              | #PERCENT( #I1, #I2 )  |
| LOG      | ln             | Natural logarithm | 1              | #LOG( #I1 )           |
| LOG10    |                | Base-10 logarithm | 1              | #LOG10( #I1 )         |

Also we can build more complex calculations, eg:

    #SUBTRACT( #DIVD( #MULT( #SUM(  #I1, #I2 ), 100), #I3), #I2)

See [ruleEvent.sql](https://github.com/shibaevv/amax/blob/ee817f4475b30c0b9833568f19d86818df22a3f8/src/test/resources/ruleEvent.sql) for more details on setting up calculation rules in database.

## Build commands
<details>
<summary>Click to expand</summary>

    sdk list java
    sdk install java 11.0.31-tem
    sdk use java 11.0.31-tem

    ./mvnw -v
    ./mvnw clean install
    ./mvnw clean test -Dtest=au.com.totemsoft.amax.RuleEventTest

    ./mvnw eclipse:clean eclipse:eclipse
    ./mvnw dependency:sources
    ./mvnw dependency:tree -DoutputFile=dependency.txt

</details>

## References
* [LMAX Disruptor](https://lmax-exchange.github.io/disruptor/)
* [The LMAX Architecture](https://martinfowler.com/articles/lmax.html)
