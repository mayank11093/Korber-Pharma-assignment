package com.koerber.order.controller;

import com.koerber.order.dto.PlaceOrderRequest;
import com.koerber.order.dto.PlaceOrderResponse;
import com.koerber.order.exception.ErrorCode;
import com.koerber.order.exception.OrderServiceException;
import com.koerber.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/order")
@Tag(name = "Order", description = "Endpoint to place orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Place an order", description = "Places an order and reserves inventory")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Order placed",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PlaceOrderResponse.class),
                            examples = {
                                    @ExampleObject(name = "created", value = """
                                            {
                                                "orderId":5001,
                                                "productId":1005,
                                                productName":"Laptop",
                                                quantity":3,
                                                "status":"PLACED",
                                                "message":"Order placed. Inventory reserved",
                                                "reservedFromBatchIds":[
                                                    11,
                                                    12
                                                ]
                                            }
                                            """)
                            })),
            @ApiResponse(responseCode = "400", description = "Bad request (validation)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PlaceOrderResponse.class),
                            examples = {
                                    @ExampleObject(name = "missingQuantity", value = """
                                            {
                                                "message":"Quantity must be positive",
                                            }
                                            """),
                                    @ExampleObject(name = "quantityZero", value = """
                                            {
                                                "message":"Quantity must be positive",
                                            }
                                            """),
                                    @ExampleObject(name = "missingProductId", value = """
                                            {
                                                "message":"Invalid product ID",
                                            }
                                            """)
                            })),
            @ApiResponse(responseCode = "409", description = "Insufficient inventory",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PlaceOrderResponse.class),
                            examples = {
                                    @ExampleObject(name = "insufficient", value = """
                                                    {
                                                        "productId": 1005,
                                                        "error": "Insufficient inventory"
                                                      }
                                            """)
                            })),
            @ApiResponse(responseCode = "502", description = "Upstream request failed",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PlaceOrderResponse.class),
                            examples = {
                                    @ExampleObject(name = "requestFailed", value = """
                                                    {
                                                         "productId": 1001,
                                                         "error": "Failed to connect to Inventory Service",
                                                         "details": "I/O error on POST request for \\"http://localhost:8081/inventory/update\\": Connection refused: connect"
                                                    }
                                            """)
                            })),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PlaceOrderResponse.class),
                            examples = {
                                    @ExampleObject(name = "error", value = """
                                                    {
                                                        "productId": 1005,
                                                        "error": "Unexpected Error"
                                                      }
                                            """)
                            }))
    })
    public ResponseEntity<PlaceOrderResponse> placeOrder(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Order request", required = true,
                    content = @Content(schema = @Schema(implementation = PlaceOrderRequest.class),
                            examples = {
                                    @ExampleObject(name = "valid", value = """
                                            {
                                                "productId":1005,
                                                "quantity":3
                                            }
                                            """),
                                    @ExampleObject(name = "zeroQuantity", value = """
                                            {
                                                "productId":1005,
                                                "quantity":0
                                            }
                                            """),
                                    @ExampleObject(name = "NoQuantity", value = """
                                            {
                                                "productId":1005
                                            }
                                            """),
                                    @ExampleObject(name = "NoProductId", value = """
                                            {
                                                "quantity":3
                                            }
                                            """)
                            }))
            @RequestBody PlaceOrderRequest placeOrderRequest) {
        if (placeOrderRequest.quantity() == null || placeOrderRequest.quantity() <= 0) {
            return ResponseEntity.badRequest()
                    .body(new PlaceOrderResponse(placeOrderRequest.productId(), "Quantity must be positive", null));
        }
        try {
            PlaceOrderResponse response = service.placeOrder(placeOrderRequest);
            return ResponseEntity.status(201).body(response);
        } catch (OrderServiceException ex) {
            HttpStatus httpStatus = deriveStatusCode(ex);
            return ResponseEntity.status(httpStatus)
                    .body(new PlaceOrderResponse(placeOrderRequest.productId(), ex.getErrorMessage(), ex.getCause() != null ? ex.getCause().getMessage() : null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new PlaceOrderResponse(placeOrderRequest.productId(), "Unexpected error", e.getMessage()));
        }
    }

    private static HttpStatus deriveStatusCode(OrderServiceException exception) {
        HttpStatus httpStatus;
        if (ErrorCode.BAD_REQUEST.equals(exception.getErrorCode())) {
            httpStatus = HttpStatus.BAD_REQUEST;
        } else if (ErrorCode.PRODUCT_NOT_FOUND.equals(exception.getErrorCode())) {
            httpStatus = HttpStatus.NOT_FOUND;
        } else if (ErrorCode.INSUFFICIENT_INVENTORY.equals(exception.getErrorCode())) {
            httpStatus = HttpStatus.CONFLICT;
        } else if (ErrorCode.REQUEST_FAILED.equals(exception.getErrorCode())) {
            httpStatus = HttpStatus.BAD_GATEWAY;
        } else {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return httpStatus;
    }
}
