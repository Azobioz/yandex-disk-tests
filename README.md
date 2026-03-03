# yandex-disk-tests

Этот репозиторий был создан с целью, чтобы принять участие в отборе

## Что можно сделать с этим репизиторием

- Запустить автотесты для сервиса Яндекс.Диска

## Какие инструменты я использовал при разработке автотестов

- **Java**
- **Gradle**
- **Rest Assured**
- **Hamcrest**
- **Docker & Docker Compose**

## Часть структуры проекта

```
src/
├── main/
└── test/
    ├──java/
       ├──ru.yandex.api
                      ├──common              # Общие тесты для всех функционалов
                      ├──disk                # Тест для функицонала с диском
                      ├──public_resources    # Тесты для функицоналов связанными с публичными ресурсами
                      ├──resources           # Тесты для функицоналов ресурсов
                      ├──BaseAPI             
  
```


## Что нужно для запуска автотестов
* Скачать Docker Desktop [здесь](https://www.docker.com/products/docker-desktop/)
* Скачать файл docker-compose.yml из репозитория 

### Локальный запуск с помощью Docker Compose

1. В командой строке перейдите на директорию с файлом docker-compose.yml
2. Пропишите в этой директории:
```
$env:TOKEN={Ваш OAuth-токен}
```
3. Пропишите в той же директории:
```
docker compose up --build
```
чтобы запустить автотесты

После всех пройденных тестов программа сама завершит работу 

В командной строке будут выводится результаты тестов по тип это:
```
CreateResourcesTest > Порядок:
PUT /v1/disk/resources?path=TestFolder 201                                                                                                                                                                               
GET /v1/disk/resources?path=TestFolder 200                                                                                                                                                                               
DELETE /v1/disk/resources?path=TestFolder 204 PASSED                                                                                                                                                                     
                                                                                                                                                                                                                        
CreateResourcesTest > GET /v1/disk/resources?path=app:/ 200 PASSED
                                                                                                                                                                                                                         
LinkToDownloadResourcesFromDiskTest > Порядок:
PUT /v1/disk/resources?path=TestFolder 201                                                                                                                                                                               
POST /v1/disk/resources/upload?path=TestFolder/image&url={url} 202                                                                                                                                                       
GET /v1/disk/operations/{operation_id} 200                                                                                                                                                                               
GET /v1/disk/resources/download?path=TestFolder/image 200                                                                                                                                                                
DELETE /v1/disk/resources?path=TestFolder 202                                                                                                                                                                            
GET /v1/disk/operations/{operation_id} 200 PASSED     
```
