# Workspace

## Overview

pnpm workspace monorepo using TypeScript. Each package manages its own dependencies. The main user-facing artifact is now a Java text similarity checker served as a web app.

## Stack

- **Monorepo tool**: pnpm workspaces
- **Node.js version**: 24
- **Package manager**: pnpm
- **TypeScript version**: 5.9
- **Java version**: GraalVM Java 19
- **API framework**: Express 5
- **Database**: PostgreSQL + Drizzle ORM
- **Validation**: Zod (`zod/v4`), `drizzle-zod`
- **API codegen**: Orval (from OpenAPI spec)
- **Build**: esbuild (CJS bundle)

## Artifacts

- `artifacts/java-text-similarity` — Java-powered web app at `/` for comparing two text inputs using preprocessing, longest common subsequence, and similarity percentage.
- `artifacts/api-server` — Shared Express API service at `/api`.
- `artifacts/mockup-sandbox` — Canvas/component preview service at `/__mockup`.

## Key Commands

- `pnpm run typecheck` — full typecheck across all TypeScript packages
- `pnpm run build` — typecheck + build all packages
- `pnpm --filter @workspace/java-text-similarity run dev` — compile and run the Java text similarity web app
- `pnpm --filter @workspace/java-text-similarity run build` — compile the Java app
- `pnpm --filter @workspace/api-spec run codegen` — regenerate API hooks and Zod schemas from OpenAPI spec
- `pnpm --filter @workspace/db run push` — push DB schema changes (dev only)
- `pnpm --filter @workspace/api-server run dev` — run API server locally

See the `pnpm-workspace` skill for workspace structure, TypeScript setup, and package details.
