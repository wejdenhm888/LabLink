import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ListPartenaireComponent } from './list-partenaire.component';

describe('ListPartenaireComponent', () => {
  let component: ListPartenaireComponent;
  let fixture: ComponentFixture<ListPartenaireComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ListPartenaireComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(ListPartenaireComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
