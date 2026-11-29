INSERT INTO categoria (nome, descricao, ativo) VALUES
    ('Eletrônicos', 'Celulares, fones, carregadores e calculadoras', TRUE),
    ('Vestuário', 'Casacos, blusas, bonés e uniformes', TRUE),
    ('Material Escolar', 'Cadernos, estojos, livros e mochilas', TRUE),
    ('Acessórios', 'Óculos, relógios, chaves e bijuterias', TRUE),
    ('Garrafas e Lancheiras', 'Garrafas térmicas, copos e lancheiras', TRUE);

INSERT INTO local (nome, bloco, descricao, ativo) VALUES
    ('Pátio Central', 'Bloco A', 'Área aberta central da escola', TRUE),
    ('Biblioteca', 'Bloco B', 'Biblioteca e sala de estudos', TRUE),
    ('Quadra Poliesportiva', 'Bloco C', 'Quadra coberta e vestiários', TRUE),
    ('Cantina', 'Bloco A', 'Cantina e refeitório', TRUE),
    ('Laboratório de Informática', 'Bloco D', 'Laboratório do segundo andar', TRUE);

INSERT INTO item (nome, descricao, data_encontrado, status, imagem_url, categoria_id, local_id) VALUES
    ('Fone', 'Fone bluetooth preto com case', '2026-09-14', 'DEVOLVIDO', 'https://images.unsplash.com/photo-1572569511254-d8f925fe2cbb?auto=format&fit=crop&w=600&q=80', (SELECT id FROM categoria WHERE nome = 'Eletrônicos'), (SELECT id FROM local WHERE nome = 'Biblioteca')),
    ('Casaco', 'Casaco de moletom azul marinho, tamanho M', '2026-09-15', 'ENCONTRADO', 'https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?auto=format&fit=crop&w=600&q=80', (SELECT id FROM categoria WHERE nome = 'Vestuário'), (SELECT id FROM local WHERE nome = 'Pátio Central')),
    ('Calculadora', 'Calculadora Casio com nome gravado', '2026-09-17', 'DEVOLVIDO', 'https://images.unsplash.com/photo-1648201637025-1c77b9be3013?auto=format&fit=crop&w=600&q=80', (SELECT id FROM categoria WHERE nome = 'Eletrônicos'), (SELECT id FROM local WHERE nome = 'Laboratório de Informática')),
    ('Estojo', 'Estojo com canetas e lápis de cor', '2026-09-18', 'ENCONTRADO', 'https://images.unsplash.com/photo-1574944558125-f8d12f23be89?auto=format&fit=crop&w=600&q=80', (SELECT id FROM categoria WHERE nome = 'Material Escolar'), (SELECT id FROM local WHERE nome = 'Biblioteca')),
    ('Garrafa', 'Garrafa de inox prata, 500ml', '2026-09-21', 'DEVOLVIDO', 'https://images.unsplash.com/photo-1602143407151-7111542de6e8?auto=format&fit=crop&w=600&q=80', (SELECT id FROM categoria WHERE nome = 'Garrafas e Lancheiras'), (SELECT id FROM local WHERE nome = 'Cantina')),
    ('Óculos', 'Armação preta, com estojo', '2026-09-22', 'ENCONTRADO', 'https://images.unsplash.com/photo-1574258495973-f010dfbb5371?auto=format&fit=crop&w=600&q=80', (SELECT id FROM categoria WHERE nome = 'Acessórios'), (SELECT id FROM local WHERE nome = 'Quadra Poliesportiva')),
    ('Mochila', 'Mochila com chaveiro de estrela', '2026-09-24', 'ENCONTRADO', 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=600&q=80', (SELECT id FROM categoria WHERE nome = 'Material Escolar'), (SELECT id FROM local WHERE nome = 'Pátio Central')),
    ('Boné', 'Boné preto com aba reta', '2026-09-25', 'DEVOLVIDO', 'https://images.unsplash.com/photo-1606483956061-46a898dce538?auto=format&fit=crop&w=600&q=80', (SELECT id FROM categoria WHERE nome = 'Vestuário'), (SELECT id FROM local WHERE nome = 'Quadra Poliesportiva')),
    ('Livro', 'Livro do 9º ano com anotações', '2026-09-28', 'ENCONTRADO', 'https://images.unsplash.com/photo-1503685374561-caac80ea1399?auto=format&fit=crop&w=600&q=80', (SELECT id FROM categoria WHERE nome = 'Material Escolar'), (SELECT id FROM local WHERE nome = 'Biblioteca')),
    ('Lancheira', 'Lancheira azul com desenho de dinossauro', '2026-09-29', 'ENCONTRADO', 'https://images.pexels.com/photos/5852270/pexels-photo-5852270.jpeg?auto=compress&cs=tinysrgb&w=600', (SELECT id FROM categoria WHERE nome = 'Garrafas e Lancheiras'), (SELECT id FROM local WHERE nome = 'Cantina')),
    ('Chave', 'Chave de casa com chaveiro de time', '2026-10-01', 'ENCONTRADO', 'https://images.pexels.com/photos/333837/pexels-photo-333837.jpeg?auto=compress&cs=tinysrgb&w=600', (SELECT id FROM categoria WHERE nome = 'Acessórios'), (SELECT id FROM local WHERE nome = 'Pátio Central')),
    ('Carregador', 'Carregador USB-C branco', '2026-10-02', 'DEVOLVIDO', 'https://images.unsplash.com/photo-1725304382197-663ae3864750?auto=format&fit=crop&w=600&q=80', (SELECT id FROM categoria WHERE nome = 'Eletrônicos'), (SELECT id FROM local WHERE nome = 'Laboratório de Informática')),
    ('Camisa', 'Camisa branca tamanho G, nome na etiqueta', '2026-10-05', 'ENCONTRADO', 'https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=600&q=80', (SELECT id FROM categoria WHERE nome = 'Vestuário'), (SELECT id FROM local WHERE nome = 'Quadra Poliesportiva')),
    ('Relógio', 'Relógio preto com pulseira de borracha', '2026-10-07', 'ENCONTRADO', 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=600&q=80', (SELECT id FROM categoria WHERE nome = 'Acessórios'), (SELECT id FROM local WHERE nome = 'Pátio Central')),
    ('Caderno', 'Caderno capa verde, 10 matérias', '2026-10-09', 'ENCONTRADO', 'https://images.unsplash.com/photo-1516728043722-b394cb2f689e?auto=format&fit=crop&w=600&q=80', (SELECT id FROM categoria WHERE nome = 'Material Escolar'), (SELECT id FROM local WHERE nome = 'Laboratório de Informática'));

INSERT INTO devolucao (item_id, nome_recebedor, turma_ou_setor, data_devolucao, observacao) VALUES
    ((SELECT id FROM item WHERE nome = 'Fone'), 'Ana Souza', '9º A', '2026-09-16', 'Comprovou com o número de série do case'),
    ((SELECT id FROM item WHERE nome = 'Calculadora'), 'Pedro Lima', '3º Ano B', '2026-09-20', NULL),
    ((SELECT id FROM item WHERE nome = 'Garrafa'), 'Mariana Costa', '7º C', '2026-09-23', 'Reconheceu o adesivo na tampa'),
    ((SELECT id FROM item WHERE nome = 'Boné'), 'Lucas Ferreira', '8º B', '2026-09-27', NULL),
    ((SELECT id FROM item WHERE nome = 'Carregador'), 'Carla Mendes', 'Secretaria', '2026-10-04', 'Retirado pela mãe do aluno');
