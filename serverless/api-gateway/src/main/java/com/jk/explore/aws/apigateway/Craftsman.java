package com.jk.explore.aws.apigateway;

/** Somebody behind the gate. At AWS this is usually a Lambda function. */
@FunctionalInterface
interface Craftsman {

    String answer(Visit visit);
}
