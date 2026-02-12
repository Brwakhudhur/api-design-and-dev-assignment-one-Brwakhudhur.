package pettopia.api.com.dtos;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.List;

@JacksonXmlRootElement(localName = "productDiscoverResponse")
public class ProductDiscoverResponseDTO {

    @JacksonXmlProperty(localName = "meta")
    private ProductDiscoverMetaDTO meta;

    @JacksonXmlElementWrapper(localName = "products")
    @JacksonXmlProperty(localName = "product")
    private List<ProductDiscoverDTO> products;

    public ProductDiscoverMetaDTO getMeta() { return meta; }
    public List<ProductDiscoverDTO> getProducts() { return products; }

    public void setMeta(ProductDiscoverMetaDTO meta) { this.meta = meta; }
    public void setProducts(List<ProductDiscoverDTO> products) { this.products = products; }
}
