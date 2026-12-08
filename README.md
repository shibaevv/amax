# The AMAX module.

AMAX is calculation engine. The module is build on LMAX Disruptor.

## List of functions implemented (case insensitive)
* sum (plus)
  - #SUM( #I1, #I2, 100 )
* subtract (minus)
  - #SUBTRACT( #I1, #I2 )
* multiply (product, mult)
  - #MULT( #I1, #I2, 100 )
* divide (div, divd)
  - #DIVD( #I1, #I2 )
* avg (div, divd)
  - #DIVD( #I1, #I2 )

| Function | Function Alias | # of arguments | Example               |
| -------- | -------------  | -------------- | --------------------- |
| SUM      | plus           | 2+             | #SUM( #I1, #I2, 100 ) |
| SUBTRACT | minus          | 2+             | #SUBTRACT( #I1, #I2 ) |
| MULTIPLY | product, mult  | 2+             | #MULT( #I1, #I2, 10 ) |
| DIVIDE   | div, divd      | 2              | #DIVD( #I1, #I2 )     |
| AVG      | avr, mean      | 2+             | #AVR( #I1, #I2, #I3 ) |

# Build commands
<details>
<summary>Click to expand</summary>

    sdk list java
    sdk install java 11.0.31-tem
    sdk use java 11.0.31-tem

    mvn -v
    mvn clean install
    mvn clean test -Dtest=au.com.totemsoft.amax.RuleEventTest

    mvn eclipse:clean eclipse:eclipse
    mvn dependency:sources
    mvn dependency:tree -DoutputFile=dependency.txt
</details>

#References

[LMAX Disruptor](https://lmax-exchange.github.io/disruptor/)

[The LMAX Architecture](https://martinfowler.com/articles/lmax.html)
