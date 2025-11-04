# High Level Design

```mermaid
---
config:
  layout: dagre
  theme: redux
  flowchart:
    curve: basis
---
flowchart TB
 subgraph subGraph0["Client App (8080)"]
        CA["Client App"]
        WC["Web Controller"]
  end
 subgraph subGraph1["Authorization Server (8081)"]
        AC["Auth Controller"]
        US["User Service"]
        JG["JWT Generator"]
        DB1[("Auth DB <br> MSSQL")]
  end
 subgraph subGraph2["BFF (8082)"]
        BC["BFF Controller"]
        BS["BFF Service"]
        OC["OAuth2 Client"]
        BJV["JWT Validator"]
  end
 subgraph subGraph3a["Quiz Service (8083)"]
        QC["Quiz Controller"]
  end
 subgraph subGraph3b["Shortlink Service (8084)"]
        SLC["Shortlink Controller"]
  end
 subgraph subGraph4a["Quiz Adaptor (8085)"]
        QAO["ORM Layer <br> JPA/Hibernate"]
  end
 subgraph subGraph4b["Shortlink Adaptor (8086)"]
        SLAO["ODM Layer <br> Spring Data MongoDB"]
  end
 subgraph subGraph5["Persistence Layer"]
        DB2[("Quiz DB <br> MSSQL")]
        DB3[("ShortLink DB <br> MongoDB")]
  end
    CA --> WC
    WC --> BC
    BC --> OC
    BC --> BJV
    BC --> BS
    AC --> US & JG
    US --> DB1
    BS --> QC & SLC & AC
    QC --> QAO
    QAO --> DB2
    SLC --> SLAO
    SLAO --> DB3
    style CA fill:#FFE0B2
    style DB1 fill:#FFCDD2
    style DB2 fill:#FFCDD2
    style DB3 fill:#C8E6C9
```