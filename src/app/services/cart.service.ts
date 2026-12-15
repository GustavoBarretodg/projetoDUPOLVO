import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { StorageService } from './storage.service';

export interface CartItem {
  id: string;
  type: 'bet' | 'bolao';
  gameType: string;
  numbers?: number[];       // so pra type 'bet'
  bolaoId?: number | string; // so pra type 'bolao'
  bolaoName?: string;        // so pra type 'bolao'
  price: number;
  createdAt: string;
  force?: boolean;           // usuario foi avisado das dezenas repetidas e quis marcar mesmo assim
  print?: boolean;           // so pra type 'bet': imprimir o cartao (R$ 0,50 sem plano)
  printOnly?: boolean;       // so pra type 'bet': nao compra o jogo, so paga a impressao
}

const CART_KEY = 'cart';

// Carrinho local (pre-login), persistido no @ionic/storage. As apostas
// so vao pra API no fluxo de pagamento, depois do login.
@Injectable({ providedIn: 'root' })
export class CartService {

  private itemsSubject = new BehaviorSubject<CartItem[]>([]);
  public items$: Observable<CartItem[]> = this.itemsSubject.asObservable();
  public count$: Observable<number> = this.items$.pipe(map(items => items.length));

  private loaded = false;

  constructor(private storage: StorageService) {
    this.load();
  }

  private async load() {
    if (this.loaded) return;
    const stored = await this.storage.get(CART_KEY).catch(() => null);
    this.itemsSubject.next(Array.isArray(stored) ? stored : []);
    this.loaded = true;
  }

  get items(): CartItem[] {
    return this.itemsSubject.value;
  }

  /** Valor dos jogos comprados (cartao "so imprimir" nao entra). */
  getTotal(): number {
    return this.items.reduce((sum, item) => sum + (item.printOnly ? 0 : item.price), 0);
  }

  /** True se ja existe no carrinho um jogo identico (mesmo tipo + mesmas dezenas). */
  has(gameType: string, numbers: number[]): boolean {
    const sorted = [...numbers].sort((a, b) => a - b);
    return this.items.some(item =>
      item.type === 'bet' &&
      item.gameType === gameType &&
      item.numbers && item.numbers.length === sorted.length &&
      item.numbers.every((n, i) => n === sorted[i])
    );
  }

  /** Adiciona uma aposta ao carrinho. Retorna false se ja existe jogo identico (mesmo tipo + mesmas dezenas). */
  add(gameType: string, numbers: number[], price: number, force = false): boolean {
    if (this.has(gameType, numbers)) return false;
    const sorted = [...numbers].sort((a, b) => a - b);

    const item: CartItem = {
      id: `${Date.now()}-${Math.floor(Math.random() * 10000)}`,
      type: 'bet',
      gameType,
      numbers: sorted,
      price,
      createdAt: new Date().toISOString(),
      ...(force ? { force: true } : {}),
    };
    this.persist([...this.items, item]);
    return true;
  }

  /** Adiciona uma cota de bolao ao carrinho. Retorna false se esse bolao ja esta no carrinho. */
  addBolao(bolaoId: number | string, gameType: string, bolaoName: string, price: number): boolean {
    const duplicate = this.items.some(item => item.type === 'bolao' && item.bolaoId === bolaoId);
    if (duplicate) return false;

    const item: CartItem = {
      id: `${Date.now()}-${Math.floor(Math.random() * 10000)}`,
      type: 'bolao',
      gameType,
      bolaoId,
      bolaoName,
      price,
      createdAt: new Date().toISOString(),
    };
    this.persist([...this.items, item]);
    return true;
  }

  isBolaoInCart(bolaoId: number | string): boolean {
    return this.items.some(item => item.type === 'bolao' && item.bolaoId === bolaoId);
  }

  get printCount(): number {
    return this.items.filter(item => item.type === 'bet' && (item.print || item.printOnly)).length;
  }

  setPrintOnly(id: string, printOnly: boolean) {
    this.persist(this.items.map(item => item.id === id && item.type === 'bet' ? { ...item, printOnly } : item));
  }

  setPrint(id: string, print: boolean) {
    this.persist(this.items.map(item => item.id === id && item.type === 'bet' ? { ...item, print } : item));
  }

  setPrintAll(print: boolean) {
    this.persist(this.items.map(item => item.type === 'bet' ? { ...item, print } : item));
  }

  remove(id: string) {
    this.persist(this.items.filter(item => item.id !== id));
  }

  clear() {
    this.persist([]);
  }

  private persist(items: CartItem[]) {
    this.itemsSubject.next(items);
    this.storage.set(CART_KEY, items);
  }
}
