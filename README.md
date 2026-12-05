# The AMAX module.

AMAX is calculation engine. The module is build on LMAX Disruptor.

    sdk list java
    sdk install java 11.0.31-tem
    sdk use java 11.0.31-tem

    mvn -v
    mvn clean install
    mvn clean test -Dtest=au.com.totemsoft.amax.RuleEventTest

    mvn eclipse:clean eclipse:eclipse
    mvn dependency:sources
    mvn dependency:tree -DoutputFile=dependency.txt

#References

[LMAX Disruptor](https://lmax-exchange.github.io/disruptor/)

[The LMAX Architecture](https://martinfowler.com/articles/lmax.html)
