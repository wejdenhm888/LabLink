import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddPartenaireComponent } from './add-partenaire.component';

describe('AddPartenaireComponent', () => {
  let component: AddPartenaireComponent;
  let fixture: ComponentFixture<AddPartenaireComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AddPartenaireComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(AddPartenaireComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
