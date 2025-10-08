package com.smartLive.ai.constants;

import com.smartLive.ai.entity.model.Shop;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;
@Data
@RequiredArgsConstructor
public class RAGContext {
    private List<Shop> shopCandidates;

    private VectorStore vectorStore;

    public List<Shop> getShopCandidates() {
        return shopCandidates;
    }

    public void setShopCandidates(List<Shop> shopCandidates) {
        this.shopCandidates = shopCandidates;
    }
}
