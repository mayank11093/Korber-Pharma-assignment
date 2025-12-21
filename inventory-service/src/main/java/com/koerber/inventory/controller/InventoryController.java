package com.koerber.inventory.controller;

import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.dto.InventoryUpdateResponse;
import com.koerber.inventory.exception.ErrorCode;
import com.koerber.inventory.exception.InventoryServiceException;
import com.koerber.inventory.model.ProductInventory;
import com.koerber.inventory.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.koerber.inventory.service.RequestValidator.validateInventoryUpdateRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ExampleObject;

@RestController
@RequestMapping("/inventory")
@Tag(name = "Inventory", description = "Endpoints to query and update inventory")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    @GetMapping("/{productId}")
    @Operation(summary = "Get inventory batches for a product", description = "Returns sorted batches for a given product id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Batches found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = InventoryResponse.class),
                            examples = {
                                    @ExampleObject(name = "success", value = """
                                            {
                                                "productId":1005,
                                                "productName":"Painkiller",
                                                "batches":[
                                                    {
                                                        "batchId":11,
                                                        "quantity":5,
                                                        "expiry":"2025-12-01"
                                                    },
                                                    {
                                                        "batchId":12,
                                                        "quantity":10,
                                                        "expiry":"2026-01-15"
                                                    }
                                                ]
                                            }
                                            """)
                            })),
            @ApiResponse(responseCode = "404", description = "Product not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = InventoryResponse.class),
                            examples = {
                                    @ExampleObject(name = "notFound", value = """
                                            {
                                               "productId": 1010,
                                               "error": "Product with id 1010 not found."
                                             }
                                            """)
                            })),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = InventoryResponse.class),
                            examples = {
                                    @ExampleObject(name = "error", value = """
                                            {
                                               "productId": 1010,
                                               "error": "Unexpected Error"
                                             }
                                            """)
                            }))
    })
    public ResponseEntity<InventoryResponse> getInventory(@Parameter(description = "Product id to lookup", required = true) @PathVariable Long productId) {
        try {
            InventoryResponse response = service.getBatchesSorted(productId);
            return ResponseEntity.ok(response);
        } catch (InventoryServiceException exception) {
            HttpStatus httpStatus = deriveStatusCode(exception);
            return ResponseEntity.status(httpStatus)
                    .body(new InventoryResponse(productId, exception.getErrorMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new InventoryResponse(productId, "Unexpected error"));
        }
    }

    @PostMapping("/update")
    @Operation(summary = "Reserve inventory for an order", description = "Reserves inventory for a given product and quantity")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Inventory reserved",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = InventoryUpdateResponse.class),
                            examples = {
                                    @ExampleObject(name = "reserved", value = """
                                                    {
                                                        "productId":1005,
                                                        "productName":"Painkiller",
                                                        "reservedFromBatchIds":[
                                                            11,
                                                            12
                                                        ],
                                                        "message":"Inventory reserved"
                                                    }
                                            """)
                            })),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = InventoryUpdateResponse.class),
                            examples = {
                                    @ExampleObject(name = "invalid", value = """
                                                    {
                                                       "productId": 1005,
                                                       "error": "Quantity should be non-null positive"
                                                     }
                                            """)
                            })),
            @ApiResponse(responseCode = "409", description = "Insufficient stock",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = InventoryUpdateResponse.class),
                            examples = {
                                    @ExampleObject(name = "insufficient", value = """
                                                    {
                                                        "productId": 1005,
                                                        "error": "Insufficient inventory"
                                                      }
                                            """)
                            })),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = InventoryUpdateResponse.class),
                            examples = {
                                    @ExampleObject(name = "error", value = """
                                                    {
                                                        "productId": 1005,
                                                        "error": "Unexpected Error"
                                                      }
                                            """)
                            }))
    })
    public ResponseEntity<InventoryUpdateResponse> updateInventory(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Inventory update request", required = true,
                    content = @Content(schema = @Schema(implementation = InventoryUpdateRequest.class),
                            examples = {
                                    @ExampleObject(name = "validRequest", value = """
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
                                    @ExampleObject(name = "noQuantity", value = """
                                            {
                                                "productId":1005
                                            }
                                            """),
                                    @ExampleObject(name = "noProductId", value = """
                                            {
                                                "quantity":3
                                            }
                                            """)

                            }))
            @RequestBody InventoryUpdateRequest inventoryUpdateRequest) {
        try {
            validateInventoryUpdateRequest(inventoryUpdateRequest);
            ProductInventory inventory = service.reserveInventory(inventoryUpdateRequest);
            return ResponseEntity.ok(new InventoryUpdateResponse(inventoryUpdateRequest.productId(), inventory.productName(),
                    inventory.batchIds(), "Inventory reserved"));
        } catch (InventoryServiceException exception) {
            HttpStatus httpStatus = deriveStatusCode(exception);
            return ResponseEntity.status(httpStatus)
                    .body(new InventoryUpdateResponse(inventoryUpdateRequest.productId(), exception.getErrorMessage()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new InventoryUpdateResponse(inventoryUpdateRequest.productId(), "Unexpected error"));
        }
    }

    private static HttpStatus deriveStatusCode(InventoryServiceException exception) {
        HttpStatus httpStatus;
        if (ErrorCode.INVALID_REQUEST.equals(exception.getErrorCode())) {
            httpStatus = HttpStatus.BAD_REQUEST;
        } else if (ErrorCode.PRODUCT_NOT_FOUND.equals(exception.getErrorCode())) {
            httpStatus = HttpStatus.NOT_FOUND;
        } else if (ErrorCode.INSUFFICIENT_STOCK.equals(exception.getErrorCode())) {
            httpStatus = HttpStatus.CONFLICT;
        } else {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return httpStatus;
    }
}