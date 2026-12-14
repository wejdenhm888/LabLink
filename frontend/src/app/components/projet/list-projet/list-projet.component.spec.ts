import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ListProjetComponent } from './list-projet.component';

describe('ListProjetComponent', () => {
  let component: ListProjetComponent;
  let fixture: ComponentFixture<ListProjetComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ListProjetComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(ListProjetComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
