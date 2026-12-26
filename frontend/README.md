# frontend

## 概要

本ディレクトリには、フロントエンドで使用する
静的リソース（HTML、CSS、JavaScript など）を配置します。

静的リソースの配信は、HTTP サーバーが担当します。

## HTTPS 対応

ローカル開発環境では、Nginx に SSL/TLS の設定を行い、
HTTPS によるアクセスを可能にしています。

Amazon ALB などのロードバランサーを使用する環境では、
ロードバランサー側で SSL/TLS を終端する構成を想定しています。

## ダミーの SSL 証明書

以下のコマンドで作成できます。

```
openssl req -x509 -newkey rsa:2048 -sha256 -nodes -keyout localhost-key.pem -out localhost.pem -days 365 -subj "/CN=localhost" -addext "subjectAltName=DNS:localhost,IP:127.0.0.1"
```