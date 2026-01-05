package com.marketplace.web3.service;

import org.springframework.stereotype.Service;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.EthGetTransactionReceipt;
import org.web3j.protocol.core.methods.response.EthTransaction;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.gas.ContractGasProvider;
import org.web3j.tx.gas.DefaultGasProvider;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigInteger;

@Service
public class Web3Service {
    
    private Web3j web3j;
    
    @Value("${web3.network.url}")
    private String web3NetworkUrl;
    
    public void initializeWeb3() {
        this.web3j = Web3j.build(new HttpService(web3NetworkUrl));
    }
    
    public Web3j getWeb3j() {
        if (web3j == null) {
            initializeWeb3();
        }
        return web3j;
    }
    
    public boolean validateTransaction(String transactionHash) {
        try {
            // Get the transaction receipt to verify if the transaction was successful
            EthGetTransactionReceipt receipt = getWeb3j().ethGetTransactionReceipt(transactionHash).send();
            
            if (receipt != null && receipt.getTransactionReceipt().isPresent()) {
                TransactionReceipt txReceipt = receipt.getTransactionReceipt().get();
                return "0x1".equals(txReceipt.getStatus()); // Successful transaction has status "0x1"
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public String getTransactionStatus(String transactionHash) {
        try {
            EthGetTransactionReceipt receipt = getWeb3j().ethGetTransactionReceipt(transactionHash).send();
            
            if (receipt != null && receipt.getTransactionReceipt().isPresent()) {
                TransactionReceipt txReceipt = receipt.getTransactionReceipt().get();
                if ("0x1".equals(txReceipt.getStatus())) {
                    return "SUCCESS";
                } else {
                    return "FAILED";
                }
            } else {
                // Transaction might still be pending
                EthTransaction transaction = getWeb3j().ethGetTransactionByHash(transactionHash).send();
                if (transaction != null && transaction.getTransaction().isPresent()) {
                    if (transaction.getTransaction().get().getBlockNumber() != null) {
                        return "PENDING";
                    } else {
                        return "NOT_FOUND";
                    }
                } else {
                    return "NOT_FOUND";
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR";
        }
    }
    
    public BigInteger getBalance(String address) {
        try {
            var balance = getWeb3j().ethGetBalance(address, org.web3j.protocol.core.DefaultBlockParameterName.LATEST).send();
            return balance.getBalance();
        } catch (Exception e) {
            e.printStackTrace();
            return BigInteger.ZERO;
        }
    }
}