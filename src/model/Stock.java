import jakarta.persistence.Id;

@Entity
@Getter
@Setter
@AllargsConstructor
@NoArgsConstructor
public class Stock {

    @Id
    private Long id;
    private String productId;
    private int quantity;

    

}
